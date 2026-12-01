// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p02_tex_uv, v_p02_blur_dxdy, v_p02_uv_scanline_step, v_p02_estimated_viewport_size_x, v_p02_texture_size_inv, v_p02_tex_uv_to_pixel_scale
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_beam_max_sigma;
uniform vec4 rp_convergence_offset_x_b;
uniform vec4 rp_convergence_offset_x_g;
uniform vec4 rp_convergence_offset_x_r;
uniform vec4 rp_convergence_offset_y_b;
uniform vec4 rp_convergence_offset_y_g;
uniform vec4 rp_convergence_offset_y_r;
uniform vec4 rp_mask_num_triads_desired;
uniform vec4 rp_mask_specify_num_triads;
uniform vec4 rp_mask_triad_size_desired;
uniform vec4 u_tex_size0;
SAMPLER2D(ORIG_LINEARIZED, 1);

#define RP_OutputSize vec4(u_viewRect.zw, 1.0/u_viewRect.zw)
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


#define bloom_approx_filter_static (2.0)
#define beam_max_sigma_static (0.3)
#define beam_misconvergence (true)
#define mask_num_triads_desired_static (480.0)
#define bloom_approx_size_x (320.0)
#define mask_resize_viewport_scale (vec2(0.0625, 0.0625))
#define mask_triads_per_tile (8.0)
#define bloom_approx_filter (bloom_approx_filter_static)
#define mask_resize_num_tiles (1.0 + 1.0)
#define mask_resize_num_triads (mask_resize_num_tiles * mask_triads_per_tile)
#define min_allowed_viewport_triads (rp_v2(mask_resize_num_triads) / mask_resize_viewport_scale)
#define under_half (0.4995)
#define ntsc_gamma (2.2)
#define assume_opaque_alpha (false)
#define linearize_input (true)
#define gamma_encode_output (true)
#define blur3_std_dev (0.62666015625)
#define bloom_diff_thresh (1.0/256.0)
vec2 get_convergence_offsets_r_vector()
{
    return vec2(rp_convergence_offset_x_r.x, rp_convergence_offset_y_r.x);
}

vec2 get_convergence_offsets_g_vector()
{
    return vec2(rp_convergence_offset_x_g.x, rp_convergence_offset_y_g.x);
}

vec2 get_convergence_offsets_b_vector()
{
    return vec2(rp_convergence_offset_x_b.x, rp_convergence_offset_y_b.x);
}

float get_intermediate_gamma() { return ntsc_gamma; }

float get_pass_input_gamma() { return get_intermediate_gamma(); }

float get_pass_output_gamma() { return get_intermediate_gamma(); }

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

vec3 tex2Dblur3x3resize( sampler2D tex, vec2 tex_uv,
    vec2 dxdy, float sigma)
{
    float denom_inv = 0.5/(sigma*sigma);
    vec2 sample4_uv = tex_uv;
    vec2 dx = vec2(dxdy.x, 0.0);
    vec2 dy = vec2(0.0, dxdy.y);
    vec2 sample1_uv = sample4_uv - dy;
    vec2 sample7_uv = sample4_uv + dy;
    vec3 sample0 = tex2D_linearize(tex, sample1_uv - dx).rgb;
    vec3 sample1 = tex2D_linearize(tex, sample1_uv).rgb;
    vec3 sample2 = tex2D_linearize(tex, sample1_uv + dx).rgb;
    vec3 sample3 = tex2D_linearize(tex, sample4_uv - dx).rgb;
    vec3 sample4 = tex2D_linearize(tex, sample4_uv).rgb;
    vec3 sample5 = tex2D_linearize(tex, sample4_uv + dx).rgb;
    vec3 sample6 = tex2D_linearize(tex, sample7_uv - dx).rgb;
    vec3 sample7 = tex2D_linearize(tex, sample7_uv).rgb;
    vec3 sample8 = tex2D_linearize(tex, sample7_uv + dx).rgb;
    float w4 = 1.0;
    float w1_3_5_7 = exp(-(dot(vec2(1.0, 0.0), vec2(1.0, 0.0))) * denom_inv);
    float w0_2_6_8 = exp(-(dot(vec2(1.0, 1.0), vec2(1.0, 1.0))) * denom_inv);
    float weight_sum_inv = 1.0/(w4 + 4.0 * (w1_3_5_7 + w0_2_6_8));
    vec3 sum = w4 * sample4 +
        w1_3_5_7 * (sample1 + sample3 + sample5 + sample7) +
        w0_2_6_8 * (sample0 + sample2 + sample6 + sample8);
    return sum * weight_sum_inv;
}

vec3 tex2Dblur3x3resize( sampler2D tex, vec2 tex_uv,
    vec2 dxdy)
{
    return tex2Dblur3x3resize(tex, tex_uv, dxdy, blur3_std_dev);
}

float get_min_sigma_to_blur_triad( float triad_size,
    float thresh)
{
    return -0.05168 + 0.6113*triad_size -
        1.122*triad_size*sqrt(0.000416 + thresh);
}

float get_bloom_approx_sigma( float output_size_x_runtime,
    float estimated_viewport_size_x)
{
    float mask_num_triads_static =
        max(min_allowed_viewport_triads.x, mask_num_triads_desired_static);
    float mask_num_triads_from_size =
        estimated_viewport_size_x/rp_mask_triad_size_desired.x;
    float mask_num_triads_runtime = max(min_allowed_viewport_triads.x,
        mix(mask_num_triads_from_size,rp_mask_num_triads_desired.x,rp_mask_specify_num_triads.x));
    float max_viewport_size_x = 1080.0*1024.0*(4.0/3.0);
    if(bloom_approx_filter > 1.5)
    {
        float asymptotic_triad_size =
            max_viewport_size_x/mask_num_triads_runtime;
        float asymptotic_sigma = get_min_sigma_to_blur_triad(
            asymptotic_triad_size, bloom_diff_thresh);
        float bloom_approx_sigma =
            asymptotic_sigma * output_size_x_runtime/max_viewport_size_x;
        return length(vec2(bloom_approx_sigma, rp_beam_max_sigma.x));
    }
    else
    {
            float output_size_x_static = bloom_approx_size_x;
        float asymptotic_triad_size =
            max_viewport_size_x/mask_num_triads_static;
        float asymptotic_sigma = get_min_sigma_to_blur_triad(
            asymptotic_triad_size, bloom_diff_thresh);
        float bloom_approx_sigma =
            asymptotic_sigma * output_size_x_static/max_viewport_size_x;
        return length(vec2(bloom_approx_sigma, beam_max_sigma_static));
    }
}

vec3 tex2Dresize_gaussian4x4(sampler2D tex, vec2 tex_uv, vec2 dxdy, vec2 tex_size, vec2 texture_size_inv, vec2 tex_uv_to_pixel_scale, float sigma)
{
    float denom_inv = 0.5/(sigma*sigma);
    vec2 curr_texel = tex_uv * tex_size;
    vec2 prev_texel =
        floor(curr_texel - rp_v2(under_half)) + rp_v2(0.5);
    vec2 prev_texel_uv = prev_texel * texture_size_inv;
    vec2 snap = vec2((dxdy.x <= texture_size_inv.x), (dxdy.y <= texture_size_inv.y));
    vec2 sample5_downsize_uv = tex_uv - 0.5 * dxdy;
    vec2 sample5_uv = mix(sample5_downsize_uv,prev_texel_uv,snap);
    vec2 dx = vec2(dxdy.x, 0.0);
    vec2 sample0_uv = sample5_uv - dxdy;
    vec2 sample10_uv = sample5_uv + dxdy;
    vec2 sample15_uv = sample5_uv + 2.0 * dxdy;
    vec2 sample1_uv = sample0_uv + dx;
    vec2 sample2_uv = sample0_uv + 2.0 * dx;
    vec2 sample3_uv = sample0_uv + 3.0 * dx;
    vec2 sample4_uv = sample5_uv - dx;
    vec2 sample6_uv = sample5_uv + dx;
    vec2 sample7_uv = sample5_uv + 2.0 * dx;
    vec2 sample8_uv = sample10_uv - 2.0 * dx;
    vec2 sample9_uv = sample10_uv - dx;
    vec2 sample11_uv = sample10_uv + dx;
    vec2 sample12_uv = sample15_uv - 3.0 * dx;
    vec2 sample13_uv = sample15_uv - 2.0 * dx;
    vec2 sample14_uv = sample15_uv - dx;
    vec3 sample0 = tex2D_linearize(tex, sample0_uv).rgb;
    vec3 sample1 = tex2D_linearize(tex, sample1_uv).rgb;
    vec3 sample2 = tex2D_linearize(tex, dx).rgb;
    vec3 sample3 = tex2D_linearize(tex, sample3_uv).rgb;
    vec3 sample4 = tex2D_linearize(tex, sample4_uv).rgb;
    vec3 sample5 = tex2D_linearize(tex, sample5_uv).rgb;
    vec3 sample6 = tex2D_linearize(tex, sample6_uv).rgb;
    vec3 sample7 = tex2D_linearize(tex, sample7_uv).rgb;
    vec3 sample8 = tex2D_linearize(tex, sample8_uv).rgb;
    vec3 sample9 = tex2D_linearize(tex, sample9_uv).rgb;
    vec3 sample10 = tex2D_linearize(tex, sample10_uv).rgb;
    vec3 sample11 = tex2D_linearize(tex, sample11_uv).rgb;
    vec3 sample12 = tex2D_linearize(tex, sample12_uv).rgb;
    vec3 sample13 = tex2D_linearize(tex, sample13_uv).rgb;
    vec3 sample14 = tex2D_linearize(tex, sample14_uv).rgb;
    vec3 sample15 = tex2D_linearize(tex, sample15_uv).rgb;
    vec2 dest_pixel = tex_uv * tex_uv_to_pixel_scale;
    vec2 sample0_offset = sample0_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample1_offset = sample1_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample2_offset = sample2_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample3_offset = sample3_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample4_offset = sample4_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample5_offset = sample5_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample6_offset = sample6_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample7_offset = sample7_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample8_offset = sample8_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample9_offset = sample9_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample10_offset = sample10_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample11_offset = sample11_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample12_offset = sample12_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample13_offset = sample13_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample14_offset = sample14_uv * tex_uv_to_pixel_scale - dest_pixel;
    vec2 sample15_offset = sample15_uv * tex_uv_to_pixel_scale - dest_pixel;
    float w0 = exp(-(dot(sample0_offset, sample0_offset)) * denom_inv);
    float w1 = exp(-(dot(sample1_offset, sample1_offset)) * denom_inv);
    float w2 = exp(-(dot(sample2_offset, sample2_offset)) * denom_inv);
    float w3 = exp(-(dot(sample3_offset, sample3_offset)) * denom_inv);
    float w4 = exp(-(dot(sample4_offset, sample4_offset)) * denom_inv);
    float w5 = exp(-(dot(sample5_offset, sample5_offset)) * denom_inv);
    float w6 = exp(-(dot(sample6_offset, sample6_offset)) * denom_inv);
    float w7 = exp(-(dot(sample7_offset, sample7_offset)) * denom_inv);
    float w8 = exp(-(dot(sample8_offset, sample8_offset)) * denom_inv);
    float w9 = exp(-(dot(sample9_offset, sample9_offset)) * denom_inv);
    float w10 = exp(-(dot(sample10_offset, sample10_offset)) * denom_inv);
    float w11 = exp(-(dot(sample11_offset, sample11_offset)) * denom_inv);
    float w12 = exp(-(dot(sample12_offset, sample12_offset)) * denom_inv);
    float w13 = exp(-(dot(sample13_offset, sample13_offset)) * denom_inv);
    float w14 = exp(-(dot(sample14_offset, sample14_offset)) * denom_inv);
    float w15 = exp(-(dot(sample15_offset, sample15_offset)) * denom_inv);
    float weight_sum_inv = 1.0/(
        w0 + w1 + w2 + w3 + w4 + w5 + w6 + w7 +
        w8 +w9 + w10 + w11 + w12 + w13 + w14 + w15);
    vec3 sum = w0 * sample0 + w1 * sample1 + w2 * sample2 + w3 * sample3 +
        w4 * sample4 + w5 * sample5 + w6 * sample6 + w7 * sample7 +
        w8 * sample8 + w9 * sample9 + w10 * sample10 + w11 * sample11 +
        w12 * sample12 + w13 * sample13 + w14 * sample14 + w15 * sample15;
    return sum * weight_sum_inv;
}

void main()
{    vec2 tex_uv = v_p02_tex_uv;
    vec2 blur_dxdy = v_p02_blur_dxdy;
    vec2 uv_scanline_step = v_p02_uv_scanline_step;
    float estimated_viewport_size_x = v_p02_estimated_viewport_size_x;
    vec2 texture_size_inv = v_p02_texture_size_inv;
    vec2 tex_uv_to_pixel_scale = v_p02_tex_uv_to_pixel_scale;

    vec2 texture_size_ = RP_SourceSize.xy;
    vec2 tex_uv_r, tex_uv_g, tex_uv_b;
    if(beam_misconvergence)
    {
        uv_scanline_step = uv_scanline_step;
        vec2 convergence_offsets_r = get_convergence_offsets_r_vector();
        vec2 convergence_offsets_g = get_convergence_offsets_g_vector();
        vec2 convergence_offsets_b = get_convergence_offsets_b_vector();
        tex_uv_r = tex_uv - convergence_offsets_r * uv_scanline_step;
        tex_uv_g = tex_uv - convergence_offsets_g * uv_scanline_step;
        tex_uv_b = tex_uv - convergence_offsets_b * uv_scanline_step;
    }
    float bloom_approx_sigma = get_bloom_approx_sigma(RP_OutputSize.xy.x,
        estimated_viewport_size_x);
    vec3 color_r, color_g, color_b, color;
    if(bloom_approx_filter > 1.5)
    {
        if(beam_misconvergence)
        {
            color_r = tex2Dresize_gaussian4x4(ORIG_LINEARIZED, tex_uv_r,
                blur_dxdy, texture_size_, texture_size_inv,
                tex_uv_to_pixel_scale, bloom_approx_sigma);
            color_g = tex2Dresize_gaussian4x4(ORIG_LINEARIZED, tex_uv_g,
                blur_dxdy, texture_size_, texture_size_inv,
                tex_uv_to_pixel_scale, bloom_approx_sigma);
            color_b = tex2Dresize_gaussian4x4(ORIG_LINEARIZED, tex_uv_b,
                blur_dxdy, texture_size_, texture_size_inv,
                tex_uv_to_pixel_scale, bloom_approx_sigma);
        }
        else
        {
            color = tex2Dresize_gaussian4x4(ORIG_LINEARIZED, tex_uv,
                blur_dxdy, texture_size_, texture_size_inv,
                tex_uv_to_pixel_scale, bloom_approx_sigma);
        }
    }
    else if(bloom_approx_filter > 0.5)
    {
        if(beam_misconvergence)
        {
            color_r = tex2Dblur3x3resize(ORIG_LINEARIZED, tex_uv_r,
                blur_dxdy, bloom_approx_sigma);
            color_g = tex2Dblur3x3resize(ORIG_LINEARIZED, tex_uv_g,
                blur_dxdy, bloom_approx_sigma);
            color_b = tex2Dblur3x3resize(ORIG_LINEARIZED, tex_uv_b,
                blur_dxdy, bloom_approx_sigma);
        }
        else
        {
            color = tex2Dblur3x3resize(ORIG_LINEARIZED, tex_uv, blur_dxdy);
        }
    }
    else
    {
        if(beam_misconvergence)
        {
            color_r = tex2D_linearize(ORIG_LINEARIZED, tex_uv_r).rgb;
            color_g = tex2D_linearize(ORIG_LINEARIZED, tex_uv_g).rgb;
            color_b = tex2D_linearize(ORIG_LINEARIZED, tex_uv_b).rgb;
        }
        else
        {
            color = tex2D_linearize(ORIG_LINEARIZED, tex_uv).rgb;
        }
    }
    if(beam_misconvergence)
    {
        color = vec3(color_r.r, color_g.g, color_b.b);
    }
    FragColor = encode_output(vec4(color, 1.0));
}

