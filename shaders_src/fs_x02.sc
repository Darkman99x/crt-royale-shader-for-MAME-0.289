// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_x02_vTexCoord, v_x02_t1, v_x02_t2, v_x02_aa_factor
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_XBR_BLENDING;
uniform vec4 u_tex_size0;
SAMPLER2D(Source, 0);
SAMPLER2D(XbrSource, 1);

#define RP_SourceSize vec4(u_tex_size0.xy, 1.0/u_tex_size0.xy)

// ---- crt-royale helper shims for bgfx ----
#if BGFX_SHADER_LANGUAGE_GLSL
#define RP_STATIC
#else
#define RP_STATIC static
#endif
vec2 rp_v2(float x){ return vec2(x, x); }
vec2 rp_v2(vec2 x){ return x; }
vec3 rp_v3(float x){ return vec3(x, x, x); }
vec3 rp_v3(vec3 x){ return x; }
vec4 rp_v4(float x){ return vec4(x, x, x, x); }
vec4 rp_v4(vec4 x){ return x; }
#if !BGFX_SHADER_LANGUAGE_GLSL
float rp_round(float x){ return round(x); }
vec2  rp_round(vec2 x) { return round(x); }
vec3  rp_round(vec3 x) { return round(x); }
vec4  rp_round(vec4 x) { return round(x); }
float rp_modf(float x, out float ip){ return modf(x, ip); }
#else
float rp_round(float x){ return floor(x + 0.5); }
vec2  rp_round(vec2 x) { return floor(x + vec2(0.5, 0.5)); }
vec3  rp_round(vec3 x) { return floor(x + vec3(0.5, 0.5, 0.5)); }
vec4  rp_round(vec4 x) { return floor(x + vec4(0.5, 0.5, 0.5, 0.5)); }
float rp_modf(float x, out float ip){ ip = (x < 0.0) ? ceil(x) : floor(x); return x - ip; }
#endif
float rp_pow(float a, float b){ return pow(a, b); }
vec2  rp_pow(vec2 a, vec2 b){ return pow(a, b); }
vec2  rp_pow(vec2 a, float b){ return pow(a, vec2(b, b)); }
vec3  rp_pow(vec3 a, vec3 b){ return pow(a, b); }
vec3  rp_pow(vec3 a, float b){ return pow(a, vec3(b, b, b)); }
vec4  rp_pow(vec4 a, vec4 b){ return pow(a, b); }
vec4  rp_pow(vec4 a, float b){ return pow(a, vec4(b, b, b, b)); }
float rsq(float x){ return 1.0/sqrt(x); }
vec2  rsq(vec2 x) { return vec2(1.0,1.0)/sqrt(x); }
vec3  rsq(vec3 x) { return vec3(1.0,1.0,1.0)/sqrt(x); }
vec4  rsq(vec4 x) { return vec4(1.0,1.0,1.0,1.0)/sqrt(x); }

// ---- xBR matrix/bool-vector emulation ----
struct M43 { vec3 c0; vec3 c1; vec3 c2; vec3 c3; };
struct M24 { vec4 c0; vec4 c1; };
M43 m43(vec3 a, vec3 b, vec3 c, vec3 d){ M43 m; m.c0=a; m.c1=b; m.c2=c; m.c3=d; return m; }
vec4 v3m43(vec3 v, M43 m){ return vec4(dot(v,m.c0), dot(v,m.c1), dot(v,m.c2), dot(v,m.c3)); }
vec4 v4m4(vec4 v, vec4 c0, vec4 c1, vec4 c2, vec4 c3){ return vec4(dot(v,c0), dot(v,c1), dot(v,c2), dot(v,c3)); }
vec4 rp_lt4(vec4 a, vec4 b){ return vec4(a.x<b.x?1.0:0.0, a.y<b.y?1.0:0.0, a.z<b.z?1.0:0.0, a.w<b.w?1.0:0.0); }
vec4 rp_ne4(vec4 a, vec4 b){ return vec4(a.x!=b.x?1.0:0.0, a.y!=b.y?1.0:0.0, a.z!=b.z?1.0:0.0, a.w!=b.w?1.0:0.0); }


#define low (vec4( 0.0, 0.0, 0.0, 0.0))
#define high (vec4(255.0, 255.0, 255.0, 255.0))
#define Y (vec3(0.2627, 0.6780, 0.0593))
#define Ao (vec4( 1.0, -1.0, -1.0, 1.0 ))
#define Bo (vec4( 1.0, 1.0, -1.0,-1.0 ))
#define Co (vec4( 1.5, 0.5, -0.5, 0.5 ))
#define Ax (vec4( 1.0, -1.0, -1.0, 1.0 ))
#define Bx (vec4( 0.5, 2.0, -0.5,-2.0 ))
#define Cx (vec4( 1.0, 1.0, -0.5, 0.0 ))
#define Ay (vec4( 1.0, -1.0, -1.0, 1.0 ))
#define By (vec4( 2.0, 0.5, -2.0,-0.5 ))
#define Cy (vec4( 2.0, 0.0, -1.0, 0.5 ))
#define Ci (vec4(0.25, 0.25, 0.25, 0.25))
vec4 LT(vec4 A, vec4 B)
{
    return rp_lt4(A, B);
}

float dist(vec3 A, vec3 B)
{
    return dot(abs(A-B), Y);
}

vec4 remapFrom01(vec4 v, vec4 low_l, vec4 high_l)
{
    return floor((mix(low_l, high_l, v))+0.5);
}

vec4 unpack_info(float i)
{
    vec4 info;
    info.x = floor((rp_modf(i/2.0, i))+0.5);
    info.y = floor((rp_modf(i/2.0, i))+0.5);
    info.z = floor((rp_modf(i/2.0, i))+0.5);
    info.w = i;
    return info;
}

M24 unpack_info2(float i)
{
    M24 info;
    info.c0.x = floor((rp_modf(i/2.0, i))+0.5);
    info.c0.y = floor((rp_modf(i/2.0, i))+0.5);
    info.c0.z = floor((rp_modf(i/2.0, i))+0.5);
    info.c0.w = floor((rp_modf(i/2.0, i))+0.5);
    info.c1.x = floor((rp_modf(i/2.0, i))+0.5);
    info.c1.y = floor((rp_modf(i/2.0, i))+0.5);
    info.c1.z = floor((rp_modf(i/2.0, i))+0.5);
    info.c1.w = i;
    return info;
}

void main()
{    vec2 vTexCoord = v_x02_vTexCoord;
    vec4 t1 = v_x02_t1;
    vec4 t2 = v_x02_t2;
    float aa_factor = v_x02_aa_factor;

    vec4 edri, edr, edr_l, edr_u, px;
    vec4 fx, fx_l, fx_u;
    vec3 res1, res2;
    vec4 fx45i, fx45, fx30, fx60;
    vec2 fp = fract(vTexCoord*RP_SourceSize.xy);
    vec3 B = texture2DLod(XbrSource, t1.xy, 0.0).rgb;
    vec3 D = texture2DLod(XbrSource, t2.xw, 0.0).rgb;
    vec3 E = texture2DLod(XbrSource, t2.yw, 0.0).rgb;
    vec3 F = texture2DLod(XbrSource, t2.zw, 0.0).rgb;
    vec3 H = texture2DLod(XbrSource, t1.xw, 0.0).rgb;
    M43 e = m43(E, E, E, E);
    M43 f = m43(F, B, D, H);
    M43 h = m43(H, F, B, D);
    fx = (Ao*fp.y+Bo*fp.x);
    fx_l = (Ax*fp.y+Bx*fp.x);
    fx_u = (Ay*fp.y+By*fp.x);
    if (rp_XBR_BLENDING.x == 1.0) {
        vec4 delta = rp_v4(aa_factor);
        vec4 deltaL = vec4(0.5, 1.0, 0.5, 1.0) * aa_factor;
        vec4 deltaU = deltaL.yxwz;
        fx45 = clamp(0.5 + (fx - Co ) / delta, 0.0, 1.0);
        fx30 = clamp(0.5 + (fx_l - Cx ) / deltaL, 0.0, 1.0);
        fx60 = clamp(0.5 + (fx_u - Cy ) / deltaU, 0.0, 1.0);
        fx45i = clamp(0.5 + (fx - Co - Ci) / delta, 0.0, 1.0);
    }
    else {
        fx45 = LT( Co, fx );
        fx30 = LT( Cx, fx_l );
        fx60 = LT( Cy, fx_u );
        fx45i = LT( Co + Ci, fx );
    }
    vec4 info = texture2DLod(Source, vTexCoord, 0.0);
    vec4 i = remapFrom01(info, low, high);
    M24 edx = unpack_info2(i.x);
    M24 edy = unpack_info2(i.y);
    M24 edz = unpack_info2(i.z);
    edr = edx.c0;
    edr_l = edy.c0;
    edr_u = edz.c0;
    edri = unpack_info(i.w);
    px = edz.c1;
    fx45i = edri * fx45i;
    fx45 = edr * fx45;
    fx30 = edr_l * fx30;
    fx60 = edr_u * fx60;
    vec4 maximos = max(max(fx30, fx60), max(fx45, fx45i));
    res1 = mix(E, mix(H, F, px.x), maximos.x);
    res2 = mix(E, mix(B, D, px.z), maximos.z);
    vec3 res1a = mix(res1, res2, step(dist(E, res1), dist(E, res2)));
    res1 = mix(E, mix(F, B, px.y), maximos.y);
    res2 = mix(E, mix(D, H, px.w), maximos.w);
    vec3 res1b = mix(res1, res2, step(dist(E, res1), dist(E, res2)));
    vec3 res = mix(res1a, res1b, step(dist(E, res1a), dist(E, res1b)));
    FragColor = vec4(res, 1.0);
}

