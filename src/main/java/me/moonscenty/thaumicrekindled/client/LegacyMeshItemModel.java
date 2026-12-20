package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyQuads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

public class LegacyMeshItemModel extends BakedModelWrapper<BakedModel> {
    public record Placed(String part, Matrix4f at) {
    }

    private final String mesh;
    private final boolean flipped;
    private final ResourceLocation texture;
    private final List<Placed> parts;

    private final LegacyCached<List<BakedQuad>> quads;

    public LegacyMeshItemModel(BakedModel ours, String mesh, boolean flipped, ResourceLocation texture,
            List<Placed> parts) {
        super(ours);
        this.mesh = mesh;
        this.flipped = flipped;
        this.texture = texture;
        this.parts = List.copyOf(parts);
        this.quads = new LegacyCached<>(() -> LegacyModels.mesh(mesh)
                .map(found -> bake(flipped ? found.flippedV() : found)).orElse(List.of()));
    }

    private boolean legacy() {
        return LegacyModels.mesh(mesh).isPresent();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        if (!legacy()) {
            return super.getQuads(state, side, random);
        }
        List<BakedQuad> own = super.getQuads(state, side, random);
        if (side != null) {
            return own;
        }
        if (own.isEmpty()) {
            return quads.get();
        }
        List<BakedQuad> both = new ArrayList<>(own);
        both.addAll(quads.get());
        return both;
    }

    @Override
    public boolean isGui3d() {
        return legacy() || super.isGui3d();
    }

    // the wrapper would forward these to the wrapped model and draw that instead

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
        getTransforms().getTransform(context).apply(leftHand, pose);
        return this;
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
        return List.of(this);
    }

    private List<BakedQuad> bake(LegacyMesh found) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        List<BakedQuad> out = new ArrayList<>();
        Vector3f normal = new Vector3f();
        Vector4f corner = new Vector4f();
        for (Placed placed : parts) {
            int group = found.group(placed.part());
            if (group < 0) {
                continue;
            }
            for (float[][] face : found.faces(group)) {
                float[][] moved = new float[face.length][];
                for (int i = 0; i < face.length; i++) {
                    placed.at().transform(corner.set(face[i][0], face[i][1], face[i][2], 1.0F));
                    moved[i] = new float[] {corner.x, corner.y, corner.z, face[i][3], face[i][4]};
                }
                LegacyMesh.normal(moved, normal);
                out.add(LegacyQuads.bake(moved, sprite, -1, normal));
            }
        }
        return List.copyOf(out);
    }
}
