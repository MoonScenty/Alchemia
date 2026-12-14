#version 150

uniform sampler2D DiffuseSampler;
uniform vec3 ColorScale;
uniform float Saturation;

in vec2 texCoord;

out vec4 fragColor;

// original color_convolve2: tint, then push the colour away from its grey, keeping the alpha
void main() {
    vec4 colour = texture(DiffuseSampler, texCoord);
    vec3 tinted = colour.rgb * ColorScale;
    float grey = dot(tinted, vec3(0.3, 0.59, 0.11));
    fragColor = vec4(grey + (tinted - grey) * Saturation, colour.a);
}
