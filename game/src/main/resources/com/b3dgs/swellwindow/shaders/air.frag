// The veils of the sky and the darkness of the rain, the formula of AirMist: the fog and the haze of salt grow toward
// the open water, the warm haze and the wet sand toward the dune, both with banks that go and lean with the wind. The
// banks are not those of AirMist at the same places. The numbers are those of AirTuning.
uniform sampler2D u_source;
uniform vec2 u_sourceSize;
uniform float zoom;
uniform float cutX;
uniform float cutY;
uniform float shore;
uniform float originX;
uniform float originY;
uniform float lean;
uniform float seaRed;
uniform float seaGreen;
uniform float seaBlue;
uniform float landRed;
uniform float landGreen;
uniform float landBlue;
uniform float seaBase;
uniform float seaBank;
uniform float seaFar;
uniform float landBase;
uniform float landBank;
uniform float landFar;
uniform float dim;
varying vec2 v_texCoord;

const float BANK_WIDTH = 224.0;
const float BANK_HEIGHT = 96.0;
const float BANKS = 16.0;
const float LARGE = 0.65;
const float BANK_FROM = 0.3;
const float BANK_TO = 0.75;
const float SEA_NEAR = 16.0;
const float LAND_NEAR = 12.0;
const float DIM_RED = 0.2;
const float DIM_GREEN = 0.15;
const float DIM_BLUE = 0.09;

float corner(vec2 cell, float count, float salt)
{
    vec3 mixed = fract(vec3(mod(cell, count), salt) * vec3(0.1031, 0.1030, 0.0973));
    mixed += dot(mixed, mixed.yxz + 33.33);
    return fract((mixed.x + mixed.y) * mixed.z);
}

float noise(vec2 place, float count, float salt)
{
    vec2 cell = floor(place);
    vec2 part = place - cell;
    part = part * part * (3.0 - 2.0 * part);
    float top = mix(corner(cell, count, salt), corner(cell + vec2(1.0, 0.0), count, salt), part.x);
    float bottom = mix(corner(cell + vec2(0.0, 1.0), count, salt), corner(cell + 1.0, count, salt), part.x);
    return mix(top, bottom, part.y);
}

void main()
{
    vec3 color = texture2D(u_source, v_texCoord).rgb * (1.0 - dim * vec3(DIM_RED, DIM_GREEN, DIM_BLUE));
    // the pixel of the beach, from the top left of the view
    vec2 place = (vec2(v_texCoord.x, 1.0 - v_texCoord.y) * u_sourceSize + vec2(cutX, cutY)) / zoom;
    float away = shore - place.y;
    float sea = smoothstep(0.0, 1.0, (away + SEA_NEAR) / seaFar);
    float land = smoothstep(0.0, 1.0, (-away - LAND_NEAR) / landFar);
    float bank = 0.0;
    if (sea * seaBank + land * landBank > 0.0)
    {
        vec2 bent = vec2(originX + place.x - lean * place.y, originY + place.y) / vec2(BANK_WIDTH, BANK_HEIGHT);
        float height = mix(noise(2.0 * bent, 2.0 * BANKS, 5.0), noise(bent, BANKS, 3.0), LARGE);
        bank = smoothstep(BANK_FROM, BANK_TO, height);
    }
    float onSea = step(0.0, away + SEA_NEAR);
    vec3 veil = mix(vec3(landRed, landGreen, landBlue), vec3(seaRed, seaGreen, seaBlue), onSea);
    float cover = sea * (seaBase + seaBank * bank) + land * (landBase + landBank * bank);
    gl_FragColor = vec4(mix(color, veil, min(cover, 1.0)), 1.0);
}
