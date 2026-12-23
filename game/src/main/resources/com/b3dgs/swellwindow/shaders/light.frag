// The light of the hour, the formula of LightGrade: the water and the land each go toward three colors, by brightness.
uniform sampler2D u_source;
uniform float strength;
uniform float waterDarkRed;
uniform float waterDarkGreen;
uniform float waterDarkBlue;
uniform float waterMiddleRed;
uniform float waterMiddleGreen;
uniform float waterMiddleBlue;
uniform float waterBrightRed;
uniform float waterBrightGreen;
uniform float waterBrightBlue;
uniform float landDarkRed;
uniform float landDarkGreen;
uniform float landDarkBlue;
uniform float landMiddleRed;
uniform float landMiddleGreen;
uniform float landMiddleBlue;
uniform float landBrightRed;
uniform float landBrightGreen;
uniform float landBrightBlue;
varying vec2 v_texCoord;

// the brightness of the dark color and of the middle one, as in LightTone
const float DARK = 0.31;
const float MIDDLE = 0.62;
// how much more blue than red the water starts, then is whole, as in LightFilter
const float WATER_FROM = 0.02;
const float WATER_TO = 0.22;

vec3 ramp(vec3 dark, vec3 middle, vec3 bright, float light)
{
    vec3 low = dark * min(light / DARK, 1.0);
    vec3 high = mix(middle, bright, clamp((light - MIDDLE) / (1.0 - MIDDLE), 0.0, 1.0));
    return mix(low, high, clamp((light - DARK) / (MIDDLE - DARK), 0.0, 1.0));
}

void main()
{
    vec3 color = texture2D(u_source, v_texCoord).rgb;
    float light = dot(color, vec3(0.299, 0.587, 0.114));
    vec3 water = ramp(vec3(waterDarkRed, waterDarkGreen, waterDarkBlue),
                      vec3(waterMiddleRed, waterMiddleGreen, waterMiddleBlue),
                      vec3(waterBrightRed, waterBrightGreen, waterBrightBlue),
                      light);
    vec3 land = ramp(vec3(landDarkRed, landDarkGreen, landDarkBlue),
                     vec3(landMiddleRed, landMiddleGreen, landMiddleBlue),
                     vec3(landBrightRed, landBrightGreen, landBrightBlue),
                     light);
    float share = smoothstep(WATER_FROM, WATER_TO, color.b - color.r);
    gl_FragColor = vec4(mix(color, mix(land, water, share), strength), 1.0);
}
