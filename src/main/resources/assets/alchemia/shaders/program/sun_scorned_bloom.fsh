#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;

out vec4 fragColor;

// original bloom2: four taps a fraction of a texel away, squared back onto the image
void main() {
    vec4 colour = texture(DiffuseSampler, texCoord);
    float bright = (colour.r + colour.g + colour.b) / 3.0;
    float reach = -0.0002;
    vec4 near = texture(DiffuseSampler, texCoord + vec2(reach, reach) * 0.7)
            + texture(DiffuseSampler, texCoord + vec2(reach, -reach) * 0.7)
            + texture(DiffuseSampler, texCoord + vec2(0.0, reach))
            + texture(DiffuseSampler, texCoord + vec2(reach, 0.0));
    near *= 10.0 / 4.8;
    vec4 glow = near * near * (0.015 - bright * 0.01);
    fragColor = (glow * 5.0 + colour) * 0.9;
}
