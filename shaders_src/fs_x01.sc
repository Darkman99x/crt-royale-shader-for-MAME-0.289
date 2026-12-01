// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_x01_vTexCoord, v_x01_t1, v_x01_t2, v_x01_t3, v_x01_t4, v_x01_t5, v_x01_t6, v_x01_t7
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_FD;
uniform vec4 rp_KA;
uniform vec4 rp_SMALL_DETAILS;
uniform vec4 rp_WP4;
uniform vec4 rp_XBR_EQ_THRESHOLD;
SAMPLER2D(Source, 0);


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


#define v2f (vec3( 65536, 256, 1))
#define zip (vec4( 1.0, 2.0, 4.0, 8.0))
#define zip2 (vec4( 16.0, 32.0, 64.0, 128.0))
#define low (vec4( 0.0, 0.0, 0.0, 0.0))
#define high (vec4(255.0, 255.0, 255.0, 255.0))
#define Y (vec3(0.2627, 0.6780, 0.0593))
#define Ysd (vec3( 0.299, 0.587, 0.114))
vec4 remapTo01(vec4 v, vec4 low_l, vec4 high_l)
{
    return clamp((v - low_l)/(high_l-low_l), 0.0, 1.0);
}

vec4 LTE(vec4 A, vec4 B)
{
    return step(A, B);
}

vec4 LT(vec4 A, vec4 B)
{
    return rp_lt4(A, B);
}

vec4 NOT(vec4 A)
{
    return (rp_v4(1.0) - A);
}

vec4 diff(vec4 A, vec4 B)
{
    return rp_ne4(A, B);
}

float dist(vec3 A, vec3 B)
{
    if (rp_SMALL_DETAILS.x < 0.5)
    {
        return dot(abs(A-B), Y);
    }
    else
    {
        return dot(abs(A-B), Ysd);
    }
}

vec4 dist4(M43 A, M43 B)
{
    return vec4(dist(A.c0,B.c0), dist(A.c1,B.c1), dist(A.c2,B.c2), dist(A.c3,B.c3));
}

vec4 eq(M43 A, M43 B)
{
    return (step(dist4(A, B), rp_v4(rp_XBR_EQ_THRESHOLD.x)));
}

vec4 neq(M43 A, M43 B)
{
    return (vec4(1.0, 1.0, 1.0, 1.0) - eq(A, B));
}

vec4 weighted_distance(M43 a, M43 b, M43 c, M43 d, M43 e, M43 f, M43 g, M43 h)
{
    if (rp_SMALL_DETAILS.x < 0.5)
    {
        return ( (1.0-rp_FD.x) * ( dist4(a,b) + dist4(a,c)) * (dist4(d,e) + dist4(d,f) ) + (5.0*rp_WP4.x) * dist4(g,h) );
    }
    else
    {
        return ( (1.0-rp_FD.x) * ( dist4(a,b) + dist4(a,c) + dist4(d,e) + dist4(d,f) - dist4(c,e) - dist4(b,f) ) + (5.0*rp_WP4.x) * dist4(g,h) );
    }
}

void main()
{    vec2 vTexCoord = v_x01_vTexCoord;
    vec4 t1 = v_x01_t1;
    vec4 t2 = v_x01_t2;
    vec4 t3 = v_x01_t3;
    vec4 t4 = v_x01_t4;
    vec4 t5 = v_x01_t5;
    vec4 t6 = v_x01_t6;
    vec4 t7 = v_x01_t7;

    vec4 edri, edr, edr_l, edr_u;
    vec4 irlv0, irlv1, irlv2l, irlv2u;
    vec3 A1 = texture2DLod(Source, t1.xw, 0.0).rgb;
    vec3 B1 = texture2DLod(Source, t1.yw, 0.0).rgb;
    vec3 C1 = texture2DLod(Source, t1.zw, 0.0).rgb;
    vec3 A = texture2DLod(Source, t2.xw, 0.0).rgb;
    vec3 B = texture2DLod(Source, t2.yw, 0.0).rgb;
    vec3 C = texture2DLod(Source, t2.zw, 0.0).rgb;
    vec3 D = texture2DLod(Source, t3.xw, 0.0).rgb;
    vec3 E = texture2DLod(Source, t3.yw, 0.0).rgb;
    vec3 F = texture2DLod(Source, t3.zw, 0.0).rgb;
    vec3 G = texture2DLod(Source, t4.xw, 0.0).rgb;
    vec3 H = texture2DLod(Source, t4.yw, 0.0).rgb;
    vec3 I = texture2DLod(Source, t4.zw, 0.0).rgb;
    vec3 G5 = texture2DLod(Source, t5.xw, 0.0).rgb;
    vec3 H5 = texture2DLod(Source, t5.yw, 0.0).rgb;
    vec3 I5 = texture2DLod(Source, t5.zw, 0.0).rgb;
    vec3 A0 = texture2DLod(Source, t6.xy, 0.0).rgb;
    vec3 D0 = texture2DLod(Source, t6.xz, 0.0).rgb;
    vec3 G0 = texture2DLod(Source, t6.xw, 0.0).rgb;
    vec3 C4 = texture2DLod(Source, t7.xy, 0.0).rgb;
    vec3 F4 = texture2DLod(Source, t7.xz, 0.0).rgb;
    vec3 I4 = texture2DLod(Source, t7.xw, 0.0).rgb;
    M43 b = m43(B, D, H, F);
    M43 c = m43(C, A, G, I);
    M43 d = m43(D, H, F, B);
    M43 e = m43(E, E, E, E);
    M43 f = m43(F, B, D, H);
    M43 g = m43(G, I, C, A);
    M43 h = m43(H, F, B, D);
    M43 i = m43(I, C, A, G);
    M43 i4 = m43(I4, C1, A0, G5);
    M43 i5 = m43(I5, C4, A1, G0);
    M43 h5 = m43(H5, F4, B1, D0);
    M43 f4 = m43(F4, B1, D0, H5);
    vec4 b_ = v3m43(v2f, b);
    vec4 c_ = v3m43(v2f, c);
    vec4 d_ = b_.yzwx;
    vec4 e_ = v3m43(v2f, e);
    vec4 f_ = b_.wxyz;
    vec4 g_ = c_.zwxy;
    vec4 h_ = b_.zwxy;
    vec4 i_ = c_.wxyz;
    vec4 i4_ = v3m43(v2f, i4);
    vec4 i5_ = v3m43(v2f, i5);
    vec4 h5_ = v3m43(v2f, h5);
    vec4 f4_ = h5_.yzwx;
    irlv0 = diff(e_, f_) * diff(e_, h_);
    irlv1 = irlv0;
    irlv1 = clamp(irlv0 * ( neq(f,b) * neq(f,c) + neq(h,d) * neq(h,g) + eq(e,i) * (neq(f,f4) * neq(f,i4) + neq(h,h5) * neq(h,i5)) + eq(e,g) + eq(e,c)), 0.0, 1.0);
    irlv2l = diff(e_, g_) * diff(d_, g_);
    irlv2u = diff(e_, c_) * diff(b_, c_);
    vec4 wd1 = weighted_distance( e, c, g, i, h5, f4, h, f );
    vec4 wd2 = weighted_distance( h, d, i5, f, i4, b, e, i );
    vec4 d_fg = dist4(f, g);
    vec4 d_hc = dist4(h, c);
    edri = LTE(wd1, wd2) * irlv0;
    edr = LT( (6.0-5.0*rp_KA.x)*wd1, wd2) * irlv1 * NOT(edri.yzwx * edri.wxyz);
    edr_l = LTE( 2.4 * d_fg, d_hc ) * irlv2l * edr * (NOT(edri.yzwx) * eq(e, c));
    edr_u = LTE( 2.4 * d_hc, d_fg ) * irlv2u * edr * (NOT(edri.wxyz) * eq(e, g));
    vec4 px = LTE(dist4(e,f), dist4(e,h));
    vec4 info = v4m4(zip,  edr, edr_l, edr_u, edri);
         info += v4m4(zip2, rp_v4(0.0), rp_v4(0.0), px, rp_v4(0.0));
    FragColor = remapTo01(info, low, high);
}

