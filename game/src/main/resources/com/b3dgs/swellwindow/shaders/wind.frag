// The streaks of the wind on the water, as WindPainter lays its pieces: a place in each cell of a grid that the wind
// drags along, where a line along the wind opens, is whole, then breaks, without a jump. The numbers are those of LightTuning.
uniform sampler2D u_source;
uniform vec2 u_sourceSize;
uniform float originX;
uniform float originY;
uniform float cutX;
uniform float cutY;
uniform float zoom;
uniform float lives;
uniform float force;
uniform float wayX;
uniform float wayY;
uniform float offshore;
uniform float shore;
varying vec2 v_texCoord;

const float CELL = 40.0;
const float CELLS = 64.0;
const float PERIOD = 2560.0;
const float TURN = 6.2831853 / PERIOD;
const float FETCH = 340.0;
const float LEAST = 0.3;
const float GUST = 1.0;
const float SHORT = 0.9;
const float THIN = 0.52;
const vec3 GLINT = vec3(0.98, 0.992, 0.988);
const vec3 SHADE = vec3(0.149, 0.133, 0.204);

vec3 draw(vec3 cell)
{
    vec3 mixed = fract(cell * vec3(0.1031, 0.1030, 0.0973));
    mixed += dot(mixed, mixed.yxz + 33.33);
    return fract((mixed.xxy + mixed.yxx) * mixed.zyx);
}

// the line of a cell at a place relative to its middle: how bright it is there, then a pixel higher
vec2 line(vec2 place, vec2 cell, vec2 way)
{
    vec2 id = mod(cell, CELLS);
    float life = lives + draw(vec3(id, 7.0)).x;
    float turn = floor(life);
    float part = life - turn;
    vec3 chance = draw(vec3(id, mod(turn, CELLS) + 11.0));
    vec3 other = draw(vec3(id.yx, mod(turn, CELLS) + 90.0));
    vec2 middle = (chance.yz - 0.5) * 0.8 * CELL;
    vec2 water = (cell + 0.5) * CELL + middle;
    float gust = 0.5 + 0.5 * sin(TURN * dot(water, vec2(3.0, 5.0))) * sin(TURN * dot(water, vec2(-4.0, 7.0)));
    float room = mix(1.0, clamp((shore - water.y + originY) / FETCH, 0.0, 1.0), offshore);
    float shown = step(chance.x, force * (LEAST + GUST * gust) * room);

    float size = clamp(floor(force * 3.0 + other.x - SHORT), 0.0, 2.0);
    float reach = (3.0 + 7.0 * size) * mix(0.2, 1.0, smoothstep(0.0, 0.3, part));
    vec2 away = place - middle;
    // both at once: the pixel, and the one over it, whose light makes a shade here
    vec2 along = dot(away, way) - vec2(0.0, way.y);
    vec2 across = dot(away, vec2(-way.y, way.x)) - vec2(0.0, way.x) - 1.7 * sin(6.28 * other.y + 0.25 * along);
    // it gets thin at its ends, and breaks: each piece of three pixels fades at its own time
    vec2 last = 0.6 + 0.42 * fract(floor((along + 64.0) / 3.0) * 0.618 + other.x);
    vec2 whole = clamp((last - part) / 0.07, 0.0, 1.0) * min(part / 0.05, 1.0);
    vec2 bright = mix(vec2(THIN), vec2(1.0), step(abs(along), vec2(0.6 * reach)));
    vec2 first = step(abs(across), vec2(0.55)) * step(abs(along), vec2(reach)) * bright;
    vec2 second = step(abs(across - 3.6), vec2(0.55)) * step(abs(along + reach * 0.4), vec2(reach * 0.4)) * THIN;
    // in a light breeze, a cat's paw instead: a few small ripples across the wind, that open then close in turn
    vec2 far = along + 0.06 * across * across + 6.0;
    vec2 paw = step(mod(far, 4.0), vec2(1.0)) * step(0.0, far) * step(far, vec2(12.9));
    vec2 wide = 5.0 * pow(sin(3.1416 * clamp((part - 0.1 * floor(far / 4.0)) / 0.7, 0.0, 1.0)), vec2(0.7));
    paw *= mix(vec2(THIN), vec2(1.0), step(abs(across), 0.5 * wide)) * step(abs(across), wide) * step(0.3, wide);
    return shown * mix(paw, whole * max(first, second), step(0.5, size));
}

void main()
{
    vec3 color = texture2D(u_source, v_texCoord).rgb;
    // the water is more green than red, unlike the sand, the foam and the suit of the surfer
    float share = smoothstep(0.12, 0.22, color.g - color.r);
    if (share > 0.0)
    {
        // the pixel of the beach, so that a streak has the pixels of the images at any zoom
        vec2 frame = floor(vec2(v_texCoord.x, 1.0 - v_texCoord.y) * u_sourceSize);
        vec2 water = floor((frame + 0.5 + vec2(cutX, cutY)) / zoom) + 0.5 + vec2(originX, originY);
        vec2 way = vec2(wayX, wayY);
        // a line stays within 36 pixels of the middle of its cell: only the four closest cells may have one here
        vec2 cell = floor(water / CELL - 0.5);
        vec2 found = line(water - (cell + 0.5) * CELL, cell, way);
        found = max(found, line(water - (cell + vec2(1.5, 0.5)) * CELL, cell + vec2(1.0, 0.0), way));
        found = max(found, line(water - (cell + vec2(0.5, 1.5)) * CELL, cell + vec2(0.0, 1.0), way));
        found = max(found, line(water - (cell + 1.5) * CELL, cell + 1.0, way));
        float shade = step(0.9, found.y) * (1.0 - step(0.01, found.x));
        color = mix(color, GLINT, 0.6 * found.x * share);
        color = mix(color, SHADE, 0.3 * shade * share);
    }
    gl_FragColor = vec4(color, 1.0);
}
