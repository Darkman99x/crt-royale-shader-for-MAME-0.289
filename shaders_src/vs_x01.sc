// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input a_position, a_texcoord0
$output v_x01_vTexCoord, v_x01_t1, v_x01_t2, v_x01_t3, v_x01_t4, v_x01_t5, v_x01_t6, v_x01_t7
#include "common.sh"

#define TexCoord a_texcoord0

uniform vec4 u_tex_size0;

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


void main()
{    vec2 vTexCoord;
    vec4 t1;
    vec4 t2;
    vec4 t3;
    vec4 t4;
    vec4 t5;
    vec4 t6;
    vec4 t7;

   gl_Position = mul(u_modelViewProj, vec4(a_position.xyz, 1.0));
   vTexCoord = TexCoord * 1.0001;
    float dx = RP_SourceSize.z;
    float dy = RP_SourceSize.w;
    t1 = vTexCoord.xxxy + vec4( -dx, 0, dx,-2.0*dy);
    t2 = vTexCoord.xxxy + vec4( -dx, 0, dx, -dy);
    t3 = vTexCoord.xxxy + vec4( -dx, 0, dx, 0);
    t4 = vTexCoord.xxxy + vec4( -dx, 0, dx, dy);
    t5 = vTexCoord.xxxy + vec4( -dx, 0, dx, 2.0*dy);
    t6 = vTexCoord.xyyy + vec4(-2.0*dx,-dy, 0, dy);
    t7 = vTexCoord.xyyy + vec4( 2.0*dx,-dy, 0, dy);
    v_x01_vTexCoord = vTexCoord;
    v_x01_t1 = t1;
    v_x01_t2 = t2;
    v_x01_t3 = t3;
    v_x01_t4 = t4;
    v_x01_t5 = t5;
    v_x01_t6 = t6;
    v_x01_t7 = t7;
}

