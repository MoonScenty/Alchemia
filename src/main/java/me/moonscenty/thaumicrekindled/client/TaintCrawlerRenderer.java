package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.TaintCrawler;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

// original RenderTaintSpider: the spider at four tenths, a quarter taller, with glowing eyes
public class TaintCrawlerRenderer extends MobRenderer<TaintCrawler, SpiderModel<TaintCrawler>> {
    private static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/taint_crawler.png");
    private static final RenderType EYES = RenderType.eyes(ThaumicRekindled.id("textures/entity/taint_crawler_eyes.png"));
    private static final float SCALE = 0.4F;

    public TaintCrawlerRenderer(EntityRendererProvider.Context context) {
        super(context, new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER)), 0.5F);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    protected void scale(TaintCrawler crawler, PoseStack pose, float partial) {
        pose.scale(SCALE, SCALE * 1.25F, SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(TaintCrawler crawler) {
        return SKIN;
    }
}
