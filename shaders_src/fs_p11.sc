// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p11_tex_uv, v_p11_video_and_texture_size_inv, v_p11_output_size_inv, v_p11_eye_pos_local, v_p11_geom_aspect_and_overscan, v_p11_global_to_local_row0, v_p11_global_to_local_row1, v_p11_global_to_local_row2
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_aa_cubic_c;
uniform vec4 rp_aa_gauss_sigma;
uniform vec4 rp_border_compress;
uniform vec4 rp_border_darkness;
uniform vec4 rp_border_size;
uniform vec4 rp_geom_mode_runtime;
uniform vec4 rp_geom_radius;
uniform vec4 rp_geom_view_dist;
uniform vec4 rp_lcd_gamma;
uniform vec4 rp_frame;
uniform vec4 u_tex_size0;
SAMPLER2D(Source, 0);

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

// ---- matrix emulation (GLSL column-major semantics, no native matrices) ----
struct M3 { vec3 c0; vec3 c1; vec3 c2; };
struct M2 { vec2 c0; vec2 c1; };
M3 m3(vec3 a, vec3 b, vec3 c){ M3 m; m.c0=a; m.c1=b; m.c2=c; return m; }
M3 m3(float a,float b,float c,float d,float e,float f,float g,float h,float i)
{ return m3(vec3(a,b,c), vec3(d,e,f), vec3(g,h,i)); }
vec3 v3m3(vec3 v, M3 m){ return vec3(dot(v,m.c0), dot(v,m.c1), dot(v,m.c2)); }
M3 m3m3(M3 a, M3 b)
{ return m3(a.c0*b.c0.x + a.c1*b.c0.y + a.c2*b.c0.z,
            a.c0*b.c1.x + a.c1*b.c1.y + a.c2*b.c1.z,
            a.c0*b.c2.x + a.c1*b.c2.y + a.c2*b.c2.z); }
M3 m3t(M3 m)
{ return m3(vec3(m.c0.x,m.c1.x,m.c2.x), vec3(m.c0.y,m.c1.y,m.c2.y), vec3(m.c0.z,m.c1.z,m.c2.z)); }
M2 m2(float a,float b,float c,float d){ M2 m; m.c0=vec2(a,b); m.c1=vec2(c,d); return m; }
vec2 v2m2(vec2 v, M2 m){ return vec2(dot(v,m.c0), dot(v,m.c1)); }
M2 m2scale(M2 m, float s){ return m2(m.c0.x*s, m.c0.y*s, m.c1.x*s, m.c1.y*s); }

#if BGFX_SHADER_LANGUAGE_GLSL
#define rp_atan2(y,x) atan(y,x)
#else
#define rp_atan2(y,x) atan2(y,x)
#endif

RP_STATIC float aa_cubic_b;
RP_STATIC float cubic_branch1_x3_coeff;
RP_STATIC float cubic_branch1_x2_coeff;
RP_STATIC float cubic_branch1_x0_coeff;
RP_STATIC float cubic_branch2_x3_coeff;
RP_STATIC float cubic_branch2_x2_coeff;
RP_STATIC float cubic_branch2_x1_coeff;
RP_STATIC float cubic_branch2_x0_coeff;

#define aa_level (12.0)
#define aa_filter (6.0)
#define aa_temporal (false)
#define aa_subpixel_r_offset_static (vec2(-1.0/3.0, 0.0))
#define geom_force_correct_tangent_matrix (true)
#define pi (3.141592653589)
#define ntsc_gamma (2.2)
#define assume_opaque_alpha (false)
#define linearize_input (true)
#define gamma_encode_output (true)
#define aa_pixel_diameter (1.0)
#define aa_lanczos_lobes (3.0)
#define aa_gauss_support (1.0 / aa_pixel_diameter)
#define aa_tent_support (1.0 / aa_pixel_diameter)
#define aa_xy_axis_importance (aa_filter < 5.5 ? rp_v2(1.0) : aa_filter < 8.5 ? vec2(1.0, 0.0) : aa_filter < 9.5 ? vec2(1.0, 1.0/aa_lanczos_lobes) : rp_v2(1.0))
#define aa_box_support (0.5)
#define aa_cubic_support (2.0)
vec2 get_aa_subpixel_r_offset()
{
            return aa_subpixel_r_offset_static;
}

float get_lcd_gamma() { return rp_lcd_gamma.x; }

float get_intermediate_gamma() { return ntsc_gamma; }

float get_output_gamma() { return get_lcd_gamma(); }

float get_pass_input_gamma() { return get_intermediate_gamma(); }

float get_pass_output_gamma() { return get_output_gamma(); }

vec4 encode_output( vec4 color)
{
    if(gamma_encode_output)
    {
        if(assume_opaque_alpha)
        {
            return vec4(rp_pow(color.rgb, rp_v3(1.0/get_pass_output_gamma())), 1.0);
        }
        else
        {
            return vec4(rp_pow(color.rgb, rp_v3(1.0/get_pass_output_gamma())), color.a);
        }
    }
    else
    {
        return color;
    }
}

vec4 decode_input( vec4 color)
{
    if(linearize_input)
    {
        if(assume_opaque_alpha)
        {
            return vec4(rp_pow(color.rgb, rp_v3(get_pass_input_gamma())), 1.0);
        }
        else
        {
            return vec4(rp_pow(color.rgb, rp_v3(get_pass_input_gamma())), color.a);
        }
    }
    else
    {
        return color;
    }
}

vec4 tex2D_linearize( sampler2D tex, vec2 tex_coords)
{ return decode_input(texture2DLod(tex, tex_coords, 0.0)); }

vec4 tex2D_linearize( sampler2D tex, vec3 tex_coords)
{ return decode_input(texture2DLod(tex, tex_coords.xy, 0.0)); }

vec4 tex2D_linearize( sampler2D tex, vec2 tex_coords, int texel_off)
{ return decode_input(texture2DLod(tex, tex_coords, texel_off)); }

vec4 tex2D_linearize( sampler2D tex, vec3 tex_coords, int texel_off)
{ return decode_input(texture2DLod(tex, tex_coords.xy, texel_off)); }

void assign_aa_cubic_constants()
{
        if(aa_filter > 5.5 && aa_filter < 7.5)
        {
            aa_cubic_b = 1.0 - 2.0*rp_aa_cubic_c.x;
            cubic_branch1_x3_coeff = 12.0 - 9.0*aa_cubic_b - 6.0*rp_aa_cubic_c.x;
            cubic_branch1_x2_coeff = -18.0 + 12.0*aa_cubic_b + 6.0*rp_aa_cubic_c.x;
            cubic_branch1_x0_coeff = 6.0 - 2.0 * aa_cubic_b;
            cubic_branch2_x3_coeff = -aa_cubic_b - 6.0 * rp_aa_cubic_c.x;
            cubic_branch2_x2_coeff = 6.0*aa_cubic_b + 30.0*rp_aa_cubic_c.x;
            cubic_branch2_x1_coeff = -12.0*aa_cubic_b - 48.0*rp_aa_cubic_c.x;
            cubic_branch2_x0_coeff = 8.0*aa_cubic_b + 24.0*rp_aa_cubic_c.x;
        }
}

vec4 get_subpixel_support_diam_and_final_axis_importance()
{
    float base_support_radius =
        aa_filter < 1.5 ? aa_box_support :
        aa_filter < 3.5 ? aa_tent_support :
        aa_filter < 5.5 ? aa_gauss_support :
        aa_filter < 7.5 ? aa_cubic_support :
        aa_filter < 9.5 ? aa_lanczos_lobes :
        aa_box_support;
    vec2 subpixel_support_radius_raw =
        rp_v2(base_support_radius) + abs(get_aa_subpixel_r_offset());
    if(aa_filter < 1.5)
    {
        vec2 subpixel_support_diam =
            2.0 * subpixel_support_radius_raw;
        vec2 final_axis_importance = rp_v2(1.0);
        return vec4(subpixel_support_diam, final_axis_importance);
    }
    else
    {
        vec2 subpixel_support_radius = max(vec2(aa_box_support, aa_box_support),
            subpixel_support_radius_raw * aa_xy_axis_importance);
        vec2 final_axis_importance = aa_xy_axis_importance *
            subpixel_support_radius_raw/subpixel_support_radius;
        vec2 subpixel_support_diam = 2.0 * subpixel_support_radius;
        return vec4(subpixel_support_diam, final_axis_importance);
    }
}

float eval_box_filter( float dist)
{
    return float(abs(dist) <= aa_box_support);
}

float eval_separable_box_filter( vec2 offset)
{
    return float((((abs(offset.x) <= aa_box_support)) && ((abs(offset.y) <= aa_box_support))));
}

float eval_tent_filter( float dist)
{
    return clamp((aa_tent_support - dist)/
        aa_tent_support, 0.0, 1.0);
}

float eval_gaussian_filter( float dist)
{
    return exp(-(dist*dist) / (2.0*rp_aa_gauss_sigma.x*rp_aa_gauss_sigma.x));
}

float eval_cubic_filter( float dist)
{
    float abs_dist = abs(dist);
    return (abs_dist < 1.0 ?
        (cubic_branch1_x3_coeff*abs_dist +
            cubic_branch1_x2_coeff)*abs_dist*abs_dist +
            cubic_branch1_x0_coeff :
        abs_dist < 2.0 ?
            ((cubic_branch2_x3_coeff*abs_dist +
                cubic_branch2_x2_coeff)*abs_dist +
                cubic_branch2_x1_coeff)*abs_dist + cubic_branch2_x0_coeff :
            0.0)/6.0;
}

vec2 eval_sinc_filter( vec2 offset)
{
    vec2 pi_offset = pi * offset;
    return sin(pi_offset)/pi_offset;
}

float eval_separable_lanczos_sinc_filter( vec2 offset_unsafe)
{
    vec2 offset = (max(abs(offset_unsafe), 0.0000152587890625));
    vec2 xy_weights = eval_sinc_filter(offset) *
        eval_sinc_filter(offset/aa_lanczos_lobes);
    return xy_weights.x * xy_weights.y;
}

float eval_jinc_filter_unorm( float x)
{
    float point3845_x = 0.38448566093564*x;
    float exp_term = exp(-(point3845_x*point3845_x));
    float point8154_plus_x = 0.815362332840791 + x;
    float cos_term = cos(point8154_plus_x);
    return (
        0.0264727330997042*min(x, 6.83134964622778) +
        0.680823557250528*exp_term +
        -0.0597255978950933*min(7.41043194481873, x)*cos_term /
            (point8154_plus_x + 0.0646074538634482*(x*x) +
            cos(x)*max(exp_term, cos(x) + cos_term)) -
        0.180837503591406);
}

float eval_jinc_filter( float dist)
{
    return eval_jinc_filter_unorm(pi * dist);
}

float eval_lanczos_jinc_filter( float dist)
{
    return eval_jinc_filter(dist) * eval_jinc_filter(dist/aa_lanczos_lobes);
}

vec3 eval_unorm_rgb_weights( vec2 offset,
    vec2 final_axis_importance)
{
    vec2 offset_g = offset * final_axis_importance;
    vec2 aa_r_offset = get_aa_subpixel_r_offset();
    vec2 offset_r = offset_g - aa_r_offset * final_axis_importance;
    vec2 offset_b = offset_g + aa_r_offset * final_axis_importance;
    if(aa_filter < 0.5)
    {
        return vec3(eval_separable_box_filter(offset_r),
            eval_separable_box_filter(offset_g),
            eval_separable_box_filter(offset_b));
    }
    else if(aa_filter < 1.5)
    {
        return vec3(eval_box_filter(length(offset_r)),
            eval_box_filter(length(offset_g)),
            eval_box_filter(length(offset_b)));
    }
    else if(aa_filter < 2.5)
    {
        return vec3(
            eval_tent_filter(offset_r.x) * eval_tent_filter(offset_r.y),
            eval_tent_filter(offset_g.x) * eval_tent_filter(offset_g.y),
            eval_tent_filter(offset_b.x) * eval_tent_filter(offset_b.y));
    }
    else if(aa_filter < 3.5)
    {
        return vec3(eval_tent_filter(length(offset_r)),
            eval_tent_filter(length(offset_g)),
            eval_tent_filter(length(offset_b)));
    }
    else if(aa_filter < 4.5)
    {
        return vec3(
            eval_gaussian_filter(offset_r.x) * eval_gaussian_filter(offset_r.y),
            eval_gaussian_filter(offset_g.x) * eval_gaussian_filter(offset_g.y),
            eval_gaussian_filter(offset_b.x) * eval_gaussian_filter(offset_b.y));
    }
    else if(aa_filter < 5.5)
    {
        return vec3(eval_gaussian_filter(length(offset_r)),
            eval_gaussian_filter(length(offset_g)),
            eval_gaussian_filter(length(offset_b)));
    }
    else if(aa_filter < 6.5)
    {
        return vec3(
            eval_cubic_filter(offset_r.x) * eval_cubic_filter(offset_r.y),
            eval_cubic_filter(offset_g.x) * eval_cubic_filter(offset_g.y),
            eval_cubic_filter(offset_b.x) * eval_cubic_filter(offset_b.y));
    }
    else if(aa_filter < 7.5)
    {
        return vec3(eval_cubic_filter(length(offset_r)),
            eval_cubic_filter(length(offset_g)),
            eval_cubic_filter(length(offset_b)));
    }
    else if(aa_filter < 8.5)
    {
        return vec3(eval_separable_lanczos_sinc_filter(offset_r),
            eval_separable_lanczos_sinc_filter(offset_g),
            eval_separable_lanczos_sinc_filter(offset_b));
    }
    else if(aa_filter < 9.5)
    {
        return vec3(eval_lanczos_jinc_filter(length(offset_r)),
            eval_lanczos_jinc_filter(length(offset_g)),
            eval_lanczos_jinc_filter(length(offset_b)));
    }
    else
    {
        return vec3(eval_separable_box_filter(offset_r),
            eval_separable_box_filter(offset_g),
            eval_separable_box_filter(offset_b));
    }
}

vec4 tex2Daa_tiled_linearize( sampler2D samp, vec2 s)
{
        return tex2D_linearize(samp, s);
}

vec2 get_frame_sign( float frame)
{
    if(aa_temporal)
    {
        float frame_odd = float(mod(frame,2.0) > 0.5);
        vec2 aa_r_offset = get_aa_subpixel_r_offset();
        vec2 mirror = -vec2(abs(aa_r_offset.x) < ((max(abs(0.0), 0.0000152587890625))), abs(aa_r_offset.y) < ((max(abs(0.0), 0.0000152587890625))));
        return mirror;
    }
    else
    {
        return vec2(1.0, 1.0);
    }
}

vec3 tex2Daa_subpixel_weights_only( sampler2D tex,
    vec2 tex_uv, M2 pixel_to_tex_uv)
{
    vec2 aa_r_offset = get_aa_subpixel_r_offset();
    vec2 aa_r_offset_uv_offset = v2m2((aa_r_offset), pixel_to_tex_uv);
    float color_g = tex2D_linearize(tex, tex_uv).g;
    float color_r = tex2D_linearize(tex, tex_uv + aa_r_offset_uv_offset).r;
    float color_b = tex2D_linearize(tex, tex_uv - aa_r_offset_uv_offset).b;
    return vec3(color_r, color_g, color_b);
}

vec3 tex2Daa4x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 4.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = vec2(1.0,1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = vec2(0.5 - grid_size*0.5,0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(2.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(0.0, 1.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = w1.bgr;
    vec3 w3 = w0.bgr;
    vec3 half_sum = w0 + w1;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = vec3(1.0,1.0,1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (w0 * sample0 + w1 * sample1 +
        w2 * sample2 + w3 * sample3);
}

vec3 tex2Daa5x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 5.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(1.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(4.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(2.0, 2.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = w1.bgr;
    vec3 w4 = w0.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/(w0 + w1 + w2 + w3 + w4);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (w0 * sample0 + w1 * sample1 +
        w2 * sample2 + w3 * sample3 + w4 * sample4);
}

vec3 tex2Daa6x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 6.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(4.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(2.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(0.0, 2.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = w2.bgr;
    vec3 w4 = w1.bgr;
    vec3 w5 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset2 = v2m2((xy_offset2 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset2).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset2).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (w0 * sample0 + w1 * sample1 + w2 * sample2 +
        w3 * sample3 + w4 * sample4 + w5 * sample5);
}

vec3 tex2Daa7x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 7.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(1.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(4.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(0.0, 2.0) * xy_step;
    vec2 xy_offset3 = xy_start_offset + vec2(3.0, 3.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = eval_unorm_rgb_weights(xy_offset3, final_axis_importance);
    vec3 w4 = w2.bgr;
    vec3 w5 = w1.bgr;
    vec3 w6 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2;
    vec3 w_sum = half_sum + half_sum.bgr + w3;
    vec3 w_sum_inv = rp_v3(1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset2 = v2m2((xy_offset2 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset2).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset2).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample6 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (
        w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6);
}

vec3 tex2Daa8x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 8.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(2.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(4.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(1.0, 2.0) * xy_step;
    vec2 xy_offset3 = xy_start_offset + vec2(7.0, 3.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = eval_unorm_rgb_weights(xy_offset3, final_axis_importance);
    vec3 w4 = w3.bgr;
    vec3 w5 = w2.bgr;
    vec3 w6 = w1.bgr;
    vec3 w7 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2 + w3;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset2 = v2m2((xy_offset2 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset3 = v2m2((xy_offset3 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset2).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset3).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset3).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset2).rgb;
    vec3 sample6 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample7 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (
        w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6 + w7 * sample7);
}

vec3 tex2Daa12x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 12.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(3.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(9.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(6.0, 2.0) * xy_step;
    vec2 xy_offset3 = xy_start_offset + vec2(1.0, 3.0) * xy_step;
    vec2 xy_offset4 = xy_start_offset + vec2(11.0, 4.0) * xy_step;
    vec2 xy_offset5 = xy_start_offset + vec2(4.0, 5.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = eval_unorm_rgb_weights(xy_offset3, final_axis_importance);
    vec3 w4 = eval_unorm_rgb_weights(xy_offset4, final_axis_importance);
    vec3 w5 = eval_unorm_rgb_weights(xy_offset5, final_axis_importance);
    vec3 w6 = w5.bgr;
    vec3 w7 = w4.bgr;
    vec3 w8 = w3.bgr;
    vec3 w9 = w2.bgr;
    vec3 w10 = w1.bgr;
    vec3 w11 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2 + w3 + w4 + w5;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/w_sum;
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset2 = v2m2((xy_offset2 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset3 = v2m2((xy_offset3 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset4 = v2m2((xy_offset4 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset5 = v2m2((xy_offset5 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset2).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset3).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset4).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset5).rgb;
    vec3 sample6 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset5).rgb;
    vec3 sample7 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset4).rgb;
    vec3 sample8 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset3).rgb;
    vec3 sample9 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset2).rgb;
    vec3 sample10 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample11 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (
        w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6 + w7 * sample7 +
        w8 * sample8 + w9 * sample9 + w10 * sample10 + w11 * sample11);
}

vec3 tex2Daa16x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 16.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(2.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(9.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(12.0, 2.0) * xy_step;
    vec2 xy_offset3 = xy_start_offset + vec2(4.0, 3.0) * xy_step;
    vec2 xy_offset4 = xy_start_offset + vec2(8.0, 4.0) * xy_step;
    vec2 xy_offset5 = xy_start_offset + vec2(14.0, 5.0) * xy_step;
    vec2 xy_offset6 = xy_start_offset + vec2(0.0, 6.0) * xy_step;
    vec2 xy_offset7 = xy_start_offset + vec2(10.0, 7.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = eval_unorm_rgb_weights(xy_offset3, final_axis_importance);
    vec3 w4 = eval_unorm_rgb_weights(xy_offset4, final_axis_importance);
    vec3 w5 = eval_unorm_rgb_weights(xy_offset5, final_axis_importance);
    vec3 w6 = eval_unorm_rgb_weights(xy_offset6, final_axis_importance);
    vec3 w7 = eval_unorm_rgb_weights(xy_offset7, final_axis_importance);
    vec3 w8 = w7.bgr;
    vec3 w9 = w6.bgr;
    vec3 w10 = w5.bgr;
    vec3 w11 = w4.bgr;
    vec3 w12 = w3.bgr;
    vec3 w13 = w2.bgr;
    vec3 w14 = w1.bgr;
    vec3 w15 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2 + w3 + w4 + w5 + w6 + w7;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset2 = v2m2((xy_offset2 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset3 = v2m2((xy_offset3 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset4 = v2m2((xy_offset4 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset5 = v2m2((xy_offset5 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset6 = v2m2((xy_offset6 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset7 = v2m2((xy_offset7 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset2).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset3).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset4).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset5).rgb;
    vec3 sample6 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset6).rgb;
    vec3 sample7 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset7).rgb;
    vec3 sample8 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset7).rgb;
    vec3 sample9 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset6).rgb;
    vec3 sample10 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset5).rgb;
    vec3 sample11 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset4).rgb;
    vec3 sample12 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset3).rgb;
    vec3 sample13 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset2).rgb;
    vec3 sample14 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample15 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (
        w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6 + w7 * sample7 +
        w8 * sample8 + w9 * sample9 + w10 * sample10 + w11 * sample11 +
        w12 * sample12 + w13 * sample13 + w14 * sample14 + w15 * sample15);
}

vec3 tex2Daa20x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 20.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(7.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(16.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(11.0, 2.0) * xy_step;
    vec2 xy_offset3 = xy_start_offset + vec2(1.0, 3.0) * xy_step;
    vec2 xy_offset4 = xy_start_offset + vec2(5.0, 4.0) * xy_step;
    vec2 xy_offset5 = xy_start_offset + vec2(15.0, 5.0) * xy_step;
    vec2 xy_offset6 = xy_start_offset + vec2(10.0, 6.0) * xy_step;
    vec2 xy_offset7 = xy_start_offset + vec2(19.0, 7.0) * xy_step;
    vec2 xy_offset8 = xy_start_offset + vec2(2.0, 8.0) * xy_step;
    vec2 xy_offset9 = xy_start_offset + vec2(6.0, 9.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = eval_unorm_rgb_weights(xy_offset3, final_axis_importance);
    vec3 w4 = eval_unorm_rgb_weights(xy_offset4, final_axis_importance);
    vec3 w5 = eval_unorm_rgb_weights(xy_offset5, final_axis_importance);
    vec3 w6 = eval_unorm_rgb_weights(xy_offset6, final_axis_importance);
    vec3 w7 = eval_unorm_rgb_weights(xy_offset7, final_axis_importance);
    vec3 w8 = eval_unorm_rgb_weights(xy_offset8, final_axis_importance);
    vec3 w9 = eval_unorm_rgb_weights(xy_offset9, final_axis_importance);
    vec3 w10 = w9.bgr;
    vec3 w11 = w8.bgr;
    vec3 w12 = w7.bgr;
    vec3 w13 = w6.bgr;
    vec3 w14 = w5.bgr;
    vec3 w15 = w4.bgr;
    vec3 w16 = w3.bgr;
    vec3 w17 = w2.bgr;
    vec3 w18 = w1.bgr;
    vec3 w19 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2 + w3 + w4 + w5 + w6 + w7 + w8 + w9;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset2 = v2m2((xy_offset2 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset3 = v2m2((xy_offset3 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset4 = v2m2((xy_offset4 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset5 = v2m2((xy_offset5 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset6 = v2m2((xy_offset6 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset7 = v2m2((xy_offset7 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset8 = v2m2((xy_offset8 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset9 = v2m2((xy_offset9 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset2).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset3).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset4).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset5).rgb;
    vec3 sample6 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset6).rgb;
    vec3 sample7 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset7).rgb;
    vec3 sample8 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset8).rgb;
    vec3 sample9 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset9).rgb;
    vec3 sample10 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset9).rgb;
    vec3 sample11 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset8).rgb;
    vec3 sample12 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset7).rgb;
    vec3 sample13 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset6).rgb;
    vec3 sample14 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset5).rgb;
    vec3 sample15 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset4).rgb;
    vec3 sample16 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset3).rgb;
    vec3 sample17 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset2).rgb;
    vec3 sample18 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample19 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (
        w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6 + w7 * sample7 +
        w8 * sample8 + w9 * sample9 + w10 * sample10 + w11 * sample11 +
        w12 * sample12 + w13 * sample13 + w14 * sample14 + w15 * sample15 +
        w16 * sample16 + w17 * sample17 + w18 * sample18 + w19 * sample19);
}

vec3 tex2Daa24x( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 24.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(6.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(16.0, 1.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(10.0, 2.0) * xy_step;
    vec2 xy_offset3 = xy_start_offset + vec2(21.0, 3.0) * xy_step;
    vec2 xy_offset4 = xy_start_offset + vec2(5.0, 4.0) * xy_step;
    vec2 xy_offset5 = xy_start_offset + vec2(15.0, 5.0) * xy_step;
    vec2 xy_offset6 = xy_start_offset + vec2(1.0, 6.0) * xy_step;
    vec2 xy_offset7 = xy_start_offset + vec2(11.0, 7.0) * xy_step;
    vec2 xy_offset8 = xy_start_offset + vec2(19.0, 8.0) * xy_step;
    vec2 xy_offset9 = xy_start_offset + vec2(23.0, 9.0) * xy_step;
    vec2 xy_offset10 = xy_start_offset + vec2(3.0, 10.0) * xy_step;
    vec2 xy_offset11 = xy_start_offset + vec2(14.0, 11.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = eval_unorm_rgb_weights(xy_offset3, final_axis_importance);
    vec3 w4 = eval_unorm_rgb_weights(xy_offset4, final_axis_importance);
    vec3 w5 = eval_unorm_rgb_weights(xy_offset5, final_axis_importance);
    vec3 w6 = eval_unorm_rgb_weights(xy_offset6, final_axis_importance);
    vec3 w7 = eval_unorm_rgb_weights(xy_offset7, final_axis_importance);
    vec3 w8 = eval_unorm_rgb_weights(xy_offset8, final_axis_importance);
    vec3 w9 = eval_unorm_rgb_weights(xy_offset9, final_axis_importance);
    vec3 w10 = eval_unorm_rgb_weights(xy_offset10, final_axis_importance);
    vec3 w11 = eval_unorm_rgb_weights(xy_offset11, final_axis_importance);
    vec3 w12 = w11.bgr;
    vec3 w13 = w10.bgr;
    vec3 w14 = w9.bgr;
    vec3 w15 = w8.bgr;
    vec3 w16 = w7.bgr;
    vec3 w17 = w6.bgr;
    vec3 w18 = w5.bgr;
    vec3 w19 = w4.bgr;
    vec3 w20 = w3.bgr;
    vec3 w21 = w2.bgr;
    vec3 w22 = w1.bgr;
    vec3 w23 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2 + w3 + w4 +
        w5 + w6 + w7 + w8 + w9 + w10 + w11;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 frame_sign = get_frame_sign(frame);
    vec2 uv_offset0 = v2m2((xy_offset0 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset1 = v2m2((xy_offset1 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset2 = v2m2((xy_offset2 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset3 = v2m2((xy_offset3 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset4 = v2m2((xy_offset4 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset5 = v2m2((xy_offset5 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset6 = v2m2((xy_offset6 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset7 = v2m2((xy_offset7 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset8 = v2m2((xy_offset8 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset9 = v2m2((xy_offset9 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset10 = v2m2((xy_offset10 * frame_sign), true_pixel_to_tex_uv);
    vec2 uv_offset11 = v2m2((xy_offset11 * frame_sign), true_pixel_to_tex_uv);
    vec3 sample0 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset0).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset1).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset2).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset3).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset4).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset5).rgb;
    vec3 sample6 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset6).rgb;
    vec3 sample7 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset7).rgb;
    vec3 sample8 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset8).rgb;
    vec3 sample9 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset9).rgb;
    vec3 sample10 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset10).rgb;
    vec3 sample11 = tex2Daa_tiled_linearize(tex, tex_uv + uv_offset11).rgb;
    vec3 sample12 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset11).rgb;
    vec3 sample13 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset10).rgb;
    vec3 sample14 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset9).rgb;
    vec3 sample15 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset8).rgb;
    vec3 sample16 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset7).rgb;
    vec3 sample17 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset6).rgb;
    vec3 sample18 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset5).rgb;
    vec3 sample19 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset4).rgb;
    vec3 sample20 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset3).rgb;
    vec3 sample21 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset2).rgb;
    vec3 sample22 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset1).rgb;
    vec3 sample23 = tex2Daa_tiled_linearize(tex, tex_uv - uv_offset0).rgb;
    return w_sum_inv * (
        w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6 + w7 * sample7 +
        w8 * sample8 + w9 * sample9 + w10 * sample10 + w11 * sample11 +
        w12 * sample12 + w13 * sample13 + w14 * sample14 + w15 * sample15 +
        w16 * sample16 + w17 * sample17 + w18 * sample18 + w19 * sample19 +
        w20 * sample20 + w21 * sample21 + w22 * sample22 + w23 * sample23);
}

vec3 tex2Daa_debug_16x_regular( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    float grid_size = 4.0;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    vec2 xy_step = rp_v2(1.0)/grid_size * subpixel_support_diameter;
    vec2 xy_start_offset = rp_v2(0.5 - grid_size*0.5) * xy_step;
    vec2 xy_offset0 = xy_start_offset + vec2(0.0, 0.0) * xy_step;
    vec2 xy_offset1 = xy_start_offset + vec2(1.0, 0.0) * xy_step;
    vec2 xy_offset2 = xy_start_offset + vec2(2.0, 0.0) * xy_step;
    vec2 xy_offset3 = xy_start_offset + vec2(3.0, 0.0) * xy_step;
    vec2 xy_offset4 = xy_start_offset + vec2(0.0, 1.0) * xy_step;
    vec2 xy_offset5 = xy_start_offset + vec2(1.0, 1.0) * xy_step;
    vec2 xy_offset6 = xy_start_offset + vec2(2.0, 1.0) * xy_step;
    vec2 xy_offset7 = xy_start_offset + vec2(3.0, 1.0) * xy_step;
    vec3 w0 = eval_unorm_rgb_weights(xy_offset0, final_axis_importance);
    vec3 w1 = eval_unorm_rgb_weights(xy_offset1, final_axis_importance);
    vec3 w2 = eval_unorm_rgb_weights(xy_offset2, final_axis_importance);
    vec3 w3 = eval_unorm_rgb_weights(xy_offset3, final_axis_importance);
    vec3 w4 = eval_unorm_rgb_weights(xy_offset4, final_axis_importance);
    vec3 w5 = eval_unorm_rgb_weights(xy_offset5, final_axis_importance);
    vec3 w6 = eval_unorm_rgb_weights(xy_offset6, final_axis_importance);
    vec3 w7 = eval_unorm_rgb_weights(xy_offset7, final_axis_importance);
    vec3 w8 = w7.bgr;
    vec3 w9 = w6.bgr;
    vec3 w10 = w5.bgr;
    vec3 w11 = w4.bgr;
    vec3 w12 = w3.bgr;
    vec3 w13 = w2.bgr;
    vec3 w14 = w1.bgr;
    vec3 w15 = w0.bgr;
    vec3 half_sum = w0 + w1 + w2 + w3 + w4 + w5 + w6 + w7;
    vec3 w_sum = half_sum + half_sum.bgr;
    vec3 w_sum_inv = rp_v3(1.0)/(w_sum);
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 uv_step_x = v2m2((vec2(xy_step.x, 0.0)), true_pixel_to_tex_uv);
    vec2 uv_step_y = v2m2((vec2(0.0, xy_step.y)), true_pixel_to_tex_uv);
    vec2 uv_offset0 = -1.5 * (uv_step_x + uv_step_y);
    vec2 sample0_uv = tex_uv + uv_offset0;
    vec2 sample4_uv = sample0_uv + uv_step_y;
    vec2 sample8_uv = sample0_uv + uv_step_y * 2.0;
    vec2 sample12_uv = sample0_uv + uv_step_y * 3.0;
    vec3 sample0 = tex2Daa_tiled_linearize(tex, sample0_uv).rgb;
    vec3 sample1 = tex2Daa_tiled_linearize(tex, sample0_uv + uv_step_x).rgb;
    vec3 sample2 = tex2Daa_tiled_linearize(tex, sample0_uv + uv_step_x * 2.0).rgb;
    vec3 sample3 = tex2Daa_tiled_linearize(tex, sample0_uv + uv_step_x * 3.0).rgb;
    vec3 sample4 = tex2Daa_tiled_linearize(tex, sample4_uv).rgb;
    vec3 sample5 = tex2Daa_tiled_linearize(tex, sample4_uv + uv_step_x).rgb;
    vec3 sample6 = tex2Daa_tiled_linearize(tex, sample4_uv + uv_step_x * 2.0).rgb;
    vec3 sample7 = tex2Daa_tiled_linearize(tex, sample4_uv + uv_step_x * 3.0).rgb;
    vec3 sample8 = tex2Daa_tiled_linearize(tex, sample8_uv).rgb;
    vec3 sample9 = tex2Daa_tiled_linearize(tex, sample8_uv + uv_step_x).rgb;
    vec3 sample10 = tex2Daa_tiled_linearize(tex, sample8_uv + uv_step_x * 2.0).rgb;
    vec3 sample11 = tex2Daa_tiled_linearize(tex, sample8_uv + uv_step_x * 3.0).rgb;
    vec3 sample12 = tex2Daa_tiled_linearize(tex, sample12_uv).rgb;
    vec3 sample13 = tex2Daa_tiled_linearize(tex, sample12_uv + uv_step_x).rgb;
    vec3 sample14 = tex2Daa_tiled_linearize(tex, sample12_uv + uv_step_x * 2.0).rgb;
    vec3 sample15 = tex2Daa_tiled_linearize(tex, sample12_uv + uv_step_x * 3.0).rgb;
    return w_sum_inv * (
        w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6 + w7 * sample7 +
        w8 * sample8 + w9 * sample9 + w10 * sample10 + w11 * sample11 +
        w12 * sample12 + w13 * sample13 + w14 * sample14 + w15 * sample15);
}

vec3 tex2Daa_debug_dynamic( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    int grid_size = 8;
    assign_aa_cubic_constants();
    vec4 ssd_fai = get_subpixel_support_diam_and_final_axis_importance();
    vec2 subpixel_support_diameter = ssd_fai.xy;
    vec2 final_axis_importance = ssd_fai.zw;
    float grid_radius_in_samples = (float(grid_size) - 1.0)/2.0;
    vec2 filter_space_offset_step =
        subpixel_support_diameter/rp_v2(grid_size);
    vec2 sample0_filter_space_offset =
        -grid_radius_in_samples * filter_space_offset_step;
    vec3 weights[64];
    vec3 weight_sum = vec3(0.0, 0.0, 0.0);
    for(int i = 0; i < grid_size; ++i)
    {
        for(int j = 0; j < grid_size; ++j)
        {
            vec2 offset = sample0_filter_space_offset +
                vec2(j, i) * filter_space_offset_step;
            vec3 weight = eval_unorm_rgb_weights(offset, final_axis_importance);
            weights[i*grid_size + j] = weight;
            weight_sum += weight;
        }
    }
    M2 true_pixel_to_tex_uv =
        m2scale(pixel_to_tex_uv, aa_pixel_diameter);
    vec2 uv_offset_step_x = v2m2((vec2(filter_space_offset_step.x, 0.0)), true_pixel_to_tex_uv);
    vec2 uv_offset_step_y = v2m2((vec2(0.0, filter_space_offset_step.y)), true_pixel_to_tex_uv);
    vec2 sample0_uv_offset = -grid_radius_in_samples *
        (uv_offset_step_x + uv_offset_step_y);
    vec2 sample0_uv = tex_uv + sample0_uv_offset;
    vec3 sum = vec3(0.0, 0.0, 0.0);
    vec3 weight_sum_inv = rp_v3(1.0)/weight_sum;
    for(int i = 0; i < grid_size; ++i)
    {
        vec2 row_i_first_sample_uv =
            sample0_uv + i * uv_offset_step_y;
        for(int j = 0; j < grid_size; ++j)
        {
            vec2 sample_uv =
                row_i_first_sample_uv + j * uv_offset_step_x;
            sum += weights[i*grid_size + j] *
                tex2Daa_tiled_linearize(tex, sample_uv).rgb;
        }
    }
    return sum * weight_sum_inv;
}

vec3 tex2Daa( sampler2D tex, vec2 tex_uv,
    M2 pixel_to_tex_uv, float frame)
{
    return (aa_level < 0.5) ? tex2D_linearize(tex, tex_uv).rgb :
        (aa_level < 3.5) ? tex2Daa_subpixel_weights_only(
            tex, tex_uv, pixel_to_tex_uv) :
        (aa_level < 4.5) ? tex2Daa4x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 5.5) ? tex2Daa5x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 6.5) ? tex2Daa6x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 7.5) ? tex2Daa7x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 11.5) ? tex2Daa8x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 15.5) ? tex2Daa12x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 19.5) ? tex2Daa16x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 23.5) ? tex2Daa20x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 253.5) ? tex2Daa24x(tex, tex_uv, pixel_to_tex_uv, frame) :
        (aa_level < 254.5) ? tex2Daa_debug_16x_regular(
            tex, tex_uv, pixel_to_tex_uv, frame) :
        tex2Daa_debug_dynamic(tex, tex_uv, pixel_to_tex_uv, frame);
}

vec2 quadratic_solve( float a, float b_over_2, float c)
{
    float discriminant = b_over_2*b_over_2 - a*c;
    float solution0 = c/(-b_over_2 + sqrt(discriminant));
    return vec2(solution0, discriminant);
}

vec2 intersect_sphere( vec3 view_vec, vec3 eye_pos_vec)
{
    float a = dot(view_vec, view_vec);
    float b_over_2 = dot(view_vec, eye_pos_vec);
    float c = dot(eye_pos_vec, eye_pos_vec) - rp_geom_radius.x*rp_geom_radius.x;
    return quadratic_solve(a, b_over_2, c);
}

vec2 intersect_cylinder( vec3 view_vec, vec3 eye_pos_vec)
{
    vec3 cylinder_top_vec = vec3(0.0, rp_geom_radius.x, 0.0);
    vec3 cylinder_axis_vec = vec3(0.0, 1.0, 0.0);
    vec3 top_to_eye_vec = eye_pos_vec - cylinder_top_vec;
    vec3 axis_x_view = cross(cylinder_axis_vec, view_vec);
    vec3 axis_x_top_to_eye = cross(cylinder_axis_vec, top_to_eye_vec);
    float a = dot(axis_x_view, axis_x_view);
    float b_over_2 = dot(axis_x_top_to_eye, axis_x_view);
    float c = dot(axis_x_top_to_eye, axis_x_top_to_eye) -
        rp_geom_radius.x*rp_geom_radius.x;
    return quadratic_solve(a, b_over_2, c);
}

vec2 cylinder_xyz_to_uv( vec3 intersection_pos_local,
    vec2 geom_aspect)
{
    float angle_from_image_center = rp_atan2(intersection_pos_local.x,intersection_pos_local.z);
    float signed_arc_len = angle_from_image_center * rp_geom_radius.x;
    vec2 square_uv = vec2(signed_arc_len, -intersection_pos_local.y);
    vec2 video_uv = square_uv / geom_aspect;
    return video_uv;
}

vec2 sphere_xyz_to_uv( vec3 intersection_pos_local,
    vec2 geom_aspect)
{
    vec3 image_center_pos_local = vec3(0.0, 0.0, rp_geom_radius.x);
    float cp_len =
        length(cross(intersection_pos_local, image_center_pos_local));
    float dp = dot(intersection_pos_local, image_center_pos_local);
    float angle_from_image_center = rp_atan2(cp_len,dp);
    float arc_len = angle_from_image_center * rp_geom_radius.x;
    vec2 square_uv_unit = normalize(vec2(intersection_pos_local.x,
        -intersection_pos_local.y));
    vec2 square_uv = arc_len * square_uv_unit;
    vec2 video_uv = square_uv / geom_aspect;
    return video_uv;
}

vec2 sphere_alt_xyz_to_uv( vec3 intersection_pos_local,
    vec2 geom_aspect)
{
    vec2 angle_from_image_center = rp_atan2(vec2(intersection_pos_local.x, -intersection_pos_local.y),intersection_pos_local.zz);
    vec2 signed_arc_len = angle_from_image_center * rp_geom_radius.x;
    vec2 video_uv = signed_arc_len / geom_aspect;
    return video_uv;
}

vec2 intersect( vec3 view_vec_local, vec3 eye_pos_local,
    float geom_mode)
{
    return geom_mode < 2.5 ? intersect_sphere(view_vec_local, eye_pos_local) :
        intersect_cylinder(view_vec_local, eye_pos_local);
}

vec2 xyz_to_uv( vec3 intersection_pos_local,
    vec2 geom_aspect, float geom_mode)
{
    return geom_mode < 1.5 ?
            sphere_xyz_to_uv(intersection_pos_local, geom_aspect) :
        geom_mode < 2.5 ?
            sphere_alt_xyz_to_uv(intersection_pos_local, geom_aspect) :
            cylinder_xyz_to_uv(intersection_pos_local, geom_aspect);
}

vec2 view_vec_to_uv( vec3 view_vec_local, vec3 eye_pos_local,
    vec2 geom_aspect, float geom_mode, out vec3 intersection_pos)
{
    vec2 intersect_dist_and_discriminant = intersect(view_vec_local,
        eye_pos_local, geom_mode);
    vec3 intersection_pos_local = eye_pos_local +
        view_vec_local * intersect_dist_and_discriminant.x;
    intersection_pos = intersection_pos_local;
    return intersect_dist_and_discriminant.y > 0.005 ?
        xyz_to_uv(intersection_pos_local, geom_aspect, geom_mode) : rp_v2(1.0);
}

M3 get_pixel_to_object_matrix( M3 global_to_local,
    vec3 eye_pos_local, vec3 view_vec_global,
    vec3 intersection_pos_local, vec3 normal,
    vec2 output_size_inv)
{
    vec3 pos = intersection_pos_local;
    vec3 eye_pos = eye_pos_local;
    vec3 view_vec_right_global = view_vec_global +
        vec3(output_size_inv.x, 0.0, 0.0);
    vec3 view_vec_down_global = view_vec_global +
        vec3(0.0, -output_size_inv.y, 0.0);
    vec3 view_vec_right_local =
        v3m3(view_vec_right_global, global_to_local);
    vec3 view_vec_down_local =
        v3m3(view_vec_down_global, global_to_local);
    vec3 intersection_vec_dot_normal = vec3(dot(pos - eye_pos, normal), dot(pos - eye_pos, normal), dot(pos - eye_pos, normal));
    vec3 right_pos = eye_pos + (intersection_vec_dot_normal /
        dot(view_vec_right_local, normal))*view_vec_right_local;
    vec3 down_pos = eye_pos + (intersection_vec_dot_normal /
        dot(view_vec_down_local, normal))*view_vec_down_local;
    vec3 object_right_vec = right_pos - pos;
    vec3 object_down_vec = down_pos - pos;
    M3 pixel_to_object = m3(
        object_right_vec.x, object_down_vec.x, 0.0,
        object_right_vec.y, object_down_vec.y, 0.0,
        object_right_vec.z, object_down_vec.z, 0.0);
    return pixel_to_object;
}

M3 get_object_to_tangent_matrix( vec3 intersection_pos_local,
    vec3 normal, vec2 geom_aspect, float geom_mode)
{
    vec3 pos = intersection_pos_local;
    vec3 x_vec = vec3(1.0, 0.0, 0.0);
    vec3 y_vec = vec3(0.0, 1.0, 0.0);
    vec3 cotangent_unscaled, cobitangent_unscaled;
    if(geom_mode < 1.5)
    {
        cotangent_unscaled = normalize(cross(y_vec, pos)) * geom_aspect.y;
        cobitangent_unscaled = normalize(cross(x_vec, pos)) * geom_aspect.x;
    }
    else if(geom_mode < 2.5)
    {
        vec3 tangent = normalize(
            cross(y_vec, vec3(pos.x, 0.0, pos.z))) * geom_aspect.x;
        vec3 bitangent = normalize(
            cross(x_vec, vec3(0.0, pos.yz))) * geom_aspect.y;
        cotangent_unscaled = cross(normal, bitangent);
        cobitangent_unscaled = cross(tangent, normal);
    }
    else
    {
        cotangent_unscaled = cross(y_vec, normal) * geom_aspect.y;
        cobitangent_unscaled = vec3(0.0, -geom_aspect.x, 0.0);
    }
    vec3 computed_normal =
        cross(cobitangent_unscaled, cotangent_unscaled);
    float inv_determinant = rsq(dot(computed_normal, computed_normal));
    vec3 cotangent = cotangent_unscaled * inv_determinant;
    vec3 cobitangent = cobitangent_unscaled * inv_determinant;
    M3 object_to_tangent = m3(cotangent, cobitangent, normal);
    return object_to_tangent;
}

vec2 get_curved_video_uv_coords_and_tangent_matrix(
    vec2 flat_video_uv, vec3 eye_pos_local,
    vec2 output_size_inv, vec2 geom_aspect,
    float geom_mode, M3 global_to_local,
    out M2 pixel_to_tangent_video_uv)
{
    vec2 view_uv = (flat_video_uv - rp_v2(0.5)) * geom_aspect;
    vec3 view_vec_global =
        vec3(view_uv.x, -view_uv.y, -rp_geom_view_dist.x);
    vec3 view_vec_local = v3m3(view_vec_global, global_to_local);
    vec3 pos;
    vec2 centered_uv = view_vec_to_uv(
        view_vec_local, eye_pos_local, geom_aspect, geom_mode, pos);
    vec2 video_uv = centered_uv + rp_v2(0.5);
        if(geom_force_correct_tangent_matrix)
        {
            vec3 normal_base = geom_mode < 2.5 ? pos :
                vec3(pos.x, 0.0, pos.z);
            vec3 normal = normalize(normal_base);
            M3 pixel_to_object = get_pixel_to_object_matrix(
                global_to_local, eye_pos_local, view_vec_global, pos, normal,
                output_size_inv);
            M3 object_to_tangent = get_object_to_tangent_matrix(
                pos, normal, geom_aspect, geom_mode);
            M3 pixel_to_tangent3x3 =
                m3m3(pixel_to_object, object_to_tangent);
            pixel_to_tangent_video_uv = m2(
                pixel_to_tangent3x3.c0.x, pixel_to_tangent3x3.c0.y, pixel_to_tangent3x3.c1.x, pixel_to_tangent3x3.c1.y);
        }
        else
        {
            pixel_to_tangent_video_uv = m2(
                output_size_inv.x, 0.0, 0.0, output_size_inv.y);
        }
    return video_uv;
}

float get_border_dim_factor( vec2 video_uv, vec2 geom_aspect)
{
    vec2 edge_dists = min(video_uv, rp_v2(1.0) - video_uv) *
        geom_aspect;
    vec2 border_penetration =
        max(rp_v2(rp_border_size.x) - edge_dists, rp_v2(0.0));
    float penetration_ratio = length(border_penetration)/rp_border_size.x;
    if (rp_border_size.x == 0.0)
        penetration_ratio = 0.0;
    float border_escape_ratio = max(1.0 - penetration_ratio, 0.0);
    float border_dim_factor =
        rp_pow(border_escape_ratio, rp_border_darkness.x) * max(1.0, rp_border_compress.x);
    return min(border_dim_factor, 1.0);
}

M2 mul_scale(vec2 scale, M2 mm)
{
    return m2(mm.c0.x*scale.x, mm.c0.y*scale.x, mm.c1.x*scale.y, mm.c1.y*scale.y);
}

void main()
{    vec2 tex_uv = v_p11_tex_uv;
    vec4 video_and_texture_size_inv = v_p11_video_and_texture_size_inv;
    vec2 output_size_inv = v_p11_output_size_inv;
    vec3 eye_pos_local = v_p11_eye_pos_local;
    vec4 geom_aspect_and_overscan = v_p11_geom_aspect_and_overscan;
    vec3 global_to_local_row0 = v_p11_global_to_local_row0;
    vec3 global_to_local_row1 = v_p11_global_to_local_row1;
    vec3 global_to_local_row2 = v_p11_global_to_local_row2;

    vec2 geom_aspect = geom_aspect_and_overscan.xy;
    vec2 geom_overscan = geom_aspect_and_overscan.zw;
    vec2 video_size_inv = video_and_texture_size_inv.xy;
    vec2 texture_size_inv = video_and_texture_size_inv.zw;
        M3 global_to_local = m3(global_to_local_row0,
            global_to_local_row1, global_to_local_row2);
        float geom_mode = rp_geom_mode_runtime.x;
    vec2 flat_video_uv = tex_uv * (RP_SourceSize.xy * video_size_inv);
    M2 pixel_to_video_uv;
    vec2 video_uv_no_geom_overscan;
    if(geom_mode > 0.5)
    {
        video_uv_no_geom_overscan =
            get_curved_video_uv_coords_and_tangent_matrix(flat_video_uv,
                eye_pos_local, output_size_inv, geom_aspect,
                geom_mode, global_to_local, pixel_to_video_uv);
    }
    else
    {
        video_uv_no_geom_overscan = flat_video_uv;
        pixel_to_video_uv = m2(
            output_size_inv.x, 0.0, 0.0, output_size_inv.y);
    }
    vec2 video_uv =
        (video_uv_no_geom_overscan - vec2(0.5, 0.5))/geom_overscan + vec2(0.5, 0.5);
    tex_uv = video_uv * (RP_SourceSize.xy * texture_size_inv);
    M2 pixel_to_tex_uv =
        mul_scale(RP_SourceSize.xy * texture_size_inv /
            geom_aspect_and_overscan.zw, pixel_to_video_uv);
    vec2 abs_aa_r_offset = abs(get_aa_subpixel_r_offset());
    bool need_subpixel_aa = false;
    vec3 color;
    if(aa_level > 0.5 && (geom_mode > 0.5 || (((geom_overscan.x != 1.0)) || ((geom_overscan.y != 1.0)))))
    {
        color = tex2Daa(Source, tex_uv, pixel_to_tex_uv, float(rp_frame.x));
    }
    else if(aa_level > 0.5 && need_subpixel_aa)
    {
        color = tex2Daa_subpixel_weights_only(
            Source, tex_uv, pixel_to_tex_uv);
    }
    else
    {
        color = tex2D_linearize(Source, tex_uv).rgb;
    }
    float border_dim_factor = get_border_dim_factor(video_uv, geom_aspect);
    vec3 final_color = color * border_dim_factor;
    FragColor = encode_output(vec4(final_color, 1.0));
}

