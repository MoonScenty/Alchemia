#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;

out vec4 fragColor;

float lightness(vec3 c) {
    return (min(min(c.r, c.g), c.b) + max(max(c.r, c.g), c.b)) * 0.5;
}

vec3 toHsl(vec3 c) {
    float high = max(max(c.r, c.g), c.b);
    float low = min(min(c.r, c.g), c.b);
    float spread = high - low;
    float l = (high + low) * 0.5;
    if (spread <= 0.0) {
        return vec3(0.0, 0.0, l);
    }
    float s = l > 0.0 && l < 1.0 ? spread / (2.0 * min(l, 1.0 - l)) : 0.0;
    float h;
    if (high == c.r) {
        h = (c.g - c.b) / spread;
    } else if (high == c.g) {
        h = 2.0 + (c.b - c.r) / spread;
    } else {
        h = 4.0 + (c.r - c.g) / spread;
    }
    return vec3(fract(h / 6.0), s, l);
}

float channel(float p, float q, float t) {
    t = fract(t);
    if (t < 1.0 / 6.0) return p + (q - p) * 6.0 * t;
    if (t < 0.5) return q;
    if (t < 2.0 / 3.0) return p + (q - p) * (2.0 / 3.0 - t) * 6.0;
    return p;
}

vec3 toRgb(vec3 hsl) {
    float l = hsl.z;
    float q = l < 0.5 ? l * (1.0 + hsl.y) : l + hsl.y - l * hsl.y;
    float p = 2.0 * l - q;
    return vec3(channel(p, q, hsl.x + 1.0 / 3.0), channel(p, q, hsl.x), channel(p, q, hsl.x - 1.0 / 3.0));
}

// original bloomColor: dark things lose colour, and the scene is exposed against its average lightness
void main() {
    vec4 colour = texture(DiffuseSampler, texCoord);
    vec3 hsl = toHsl(colour.rgb);
    hsl.y *= 0.5 + min(0.2, hsl.z) * 2.5;
    vec4 toned = vec4(toRgb(hsl), colour.a);

    vec3 overall = vec3(0.0);
    for (int across = 1; across <= 9; across++) {
        for (int down = 1; down <= 9; down++) {
            overall += texture(DiffuseSampler, vec2(across, down) / 10.0).rgb;
        }
    }
    float exposure = clamp(0.3 / max(lightness(overall / 81.0), 0.0001), 0.7, 4.0);
    fragColor = toned * exposure * 0.4 + toned * 0.6;
}
