// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p07_video_uv, v_p07_scanline_tex_uv, v_p07_blur3x3_tex_uv, v_p07_halation_tex_uv, v_p07_scanline_texture_size_inv, v_p07_mask_tile_start_uv_and_size, v_p07_mask_tiles_per_screen
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_beam_horiz_filter;
uniform vec4 rp_beam_horiz_linear_rgb_weight;
uniform vec4 rp_beam_horiz_sigma;
uniform vec4 rp_convergence_offset_x_b;
uniform vec4 rp_convergence_offset_x_g;
uniform vec4 rp_convergence_offset_x_r;
uniform vec4 rp_halation_weight;
uniform vec4 rp_mask_sample_mode_desired;
uniform vec4 rp_mask_type;
uniform vec4 u_tex_size4;
SAMPLER2D(mask_grille_texture_large, 1);
SAMPLER2D(mask_slot_texture_large, 2);
SAMPLER2D(mask_shadow_texture_large, 3);
SAMPLER2D(VERTICAL_SCANLINES, 4);
SAMPLER2D(HALATION_BLUR, 6);
SAMPLER2D(MASK_RESIZE, 7);

#define RP_VERTICAL_SCANLINESSize vec4(u_tex_size4.xy, 1.0/u_tex_size4.xy)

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


#define levels_autodim_temp (0.5)
#define beam_misconvergence (true)
#define pi (3.141592653589)
#define under_half (0.4995)
#define ntsc_gamma (2.2)
#define assume_opaque_alpha (false)
#define linearize_input (true)
#define gamma_encode_output (true)
vec3 get_convergence_offsets_x_vector()
{
    return vec3(rp_convergence_offset_x_r.x, rp_convergence_offset_x_g.x,
        rp_convergence_offset_x_b.x);
}

float get_mask_sample_mode()
{
            return rp_mask_sample_mode_desired.x;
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

vec3 get_raw_interpolated_color( vec3 color0,
    vec3 color1, vec3 color2, vec3 color3,
    vec4 weights)
{
    return max((color0*weights.x + color1*weights.y + color2*weights.z + color3*weights.w), 0.0);
}

vec3 get_interpolated_linear_color( vec3 color0, vec3 color1,
    vec3 color2, vec3 color3, vec4 weights)
{
    float intermediate_gamma = get_intermediate_gamma();
            vec3 gamma_mixed_color = rp_pow(get_raw_interpolated_color(
                color0, color1, color2, color3, weights), intermediate_gamma);
            vec3 linear_mixed_color = get_raw_interpolated_color(
                rp_pow(color0, rp_v3(intermediate_gamma)),
                rp_pow(color1, rp_v3(intermediate_gamma)),
                rp_pow(color2, rp_v3(intermediate_gamma)),
                rp_pow(color3, rp_v3(intermediate_gamma)),
                weights);
            return mix(gamma_mixed_color,linear_mixed_color,rp_beam_horiz_linear_rgb_weight.x);
}

vec3 get_scanline_color( sampler2D tex, vec2 scanline_uv,
    vec2 uv_step_x, vec4 weights)
{
    vec3 color1 = texture2DLod(tex, scanline_uv, 0.0).rgb;
    vec3 color2 = texture2DLod(tex, scanline_uv + uv_step_x, 0.0).rgb;
    vec3 color0 = rp_v3(0.0);
    vec3 color3 = rp_v3(0.0);
    if(rp_beam_horiz_filter.x > 0.5)
    {
        color0 = texture2DLod(tex, scanline_uv - uv_step_x, 0.0).rgb;
        color3 = texture2DLod(tex, scanline_uv + 2.0 * uv_step_x, 0.0).rgb;
    }
    return get_interpolated_linear_color(color0, color1, color2, color3, weights);
}

vec3 sample_single_scanline_horizontal( sampler2D tex,
    vec2 tex_uv, vec2 tex_size,
    vec2 texture_size_inv)
{
    vec2 curr_texel = tex_uv * tex_size;
    vec2 prev_texel =
        floor(curr_texel - rp_v2(under_half)) + rp_v2(0.5);
    vec2 prev_texel_hor = vec2(prev_texel.x, curr_texel.y);
    vec2 prev_texel_hor_uv = prev_texel_hor * texture_size_inv;
    float prev_dist = curr_texel.x - prev_texel_hor.x;
    vec4 sample_dists = vec4(1.0 + prev_dist, prev_dist,
        1.0 - prev_dist, 2.0 - prev_dist);
    vec4 weights;
    if(rp_beam_horiz_filter.x < 0.5)
    {
        float x = sample_dists.y;
        float w2 = x*x*x*(x*(x*6.0 - 15.0) + 10.0);
        weights = vec4(0.0, 1.0 - w2, w2, 0.0);
    }
    else if(rp_beam_horiz_filter.x < 1.5)
    {
        float inner_denom_inv = 1.0/(2.0*rp_beam_horiz_sigma.x*rp_beam_horiz_sigma.x);
        weights = exp(-(sample_dists*sample_dists)*inner_denom_inv);
    }
    else
    {
        vec4 pi_dists = (max(abs(sample_dists * pi), 0.0000152587890625));
        weights = 2.0 * sin(pi_dists) * sin(pi_dists * 0.5) /
            (pi_dists * pi_dists);
    }
    vec4 final_weights = weights/dot(weights, rp_v4(1.0));
    vec2 uv_step_x = vec2(texture_size_inv.x, 0.0);
    return get_scanline_color(
        tex, prev_texel_hor_uv, uv_step_x, final_weights);
}

vec3 sample_rgb_scanline_horizontal( sampler2D tex,
    vec2 tex_uv, vec2 tex_size,
    vec2 texture_size_inv)
{
    if(beam_misconvergence)
    {
        vec3 convergence_offsets_rgb =
            get_convergence_offsets_x_vector();
        vec3 offset_u_rgb =
            convergence_offsets_rgb * texture_size_inv.xxx;
        vec2 scanline_uv_r = tex_uv - vec2(offset_u_rgb.r, 0.0);
        vec2 scanline_uv_g = tex_uv - vec2(offset_u_rgb.g, 0.0);
        vec2 scanline_uv_b = tex_uv - vec2(offset_u_rgb.b, 0.0);
        vec3 sample_r = sample_single_scanline_horizontal(
            tex, scanline_uv_r, tex_size, texture_size_inv);
        vec3 sample_g = sample_single_scanline_horizontal(
            tex, scanline_uv_g, tex_size, texture_size_inv);
        vec3 sample_b = sample_single_scanline_horizontal(
            tex, scanline_uv_b, tex_size, texture_size_inv);
        return vec3(sample_r.r, sample_g.g, sample_b.b);
    }
    else
    {
        return sample_single_scanline_horizontal(tex, tex_uv, tex_size,
            texture_size_inv);
    }
}

vec2 convert_phosphor_tile_uv_wrap_to_tex_uv( vec2 tile_uv_wrap,
    vec4 mask_tile_start_uv_and_size)
{
    if(get_mask_sample_mode() < 0.5)
    {
            vec2 tile_uv = (fract(tile_uv_wrap * 0.5)) * 2.0;
        vec2 mask_tex_uv = mask_tile_start_uv_and_size.xy +
            tile_uv * mask_tile_start_uv_and_size.zw;
        return mask_tex_uv;
    }
    else
    {
        return tile_uv_wrap;
    }
}

vec4 tex2Dtiled_mask_linearize( sampler2D tex,
    vec2 tex_uv)
{
                return tex2D_linearize(tex, tex_uv);
}

void main()
{    vec2 video_uv = v_p07_video_uv;
    vec2 scanline_tex_uv = v_p07_scanline_tex_uv;
    vec2 blur3x3_tex_uv = v_p07_blur3x3_tex_uv;
    vec2 halation_tex_uv = v_p07_halation_tex_uv;
    vec2 scanline_texture_size_inv = v_p07_scanline_texture_size_inv;
    vec4 mask_tile_start_uv_and_size = v_p07_mask_tile_start_uv_and_size;
    vec2 mask_tiles_per_screen = v_p07_mask_tiles_per_screen;

    vec3 scanline_color_dim = sample_rgb_scanline_horizontal(
        VERTICAL_SCANLINES, scanline_tex_uv,
        RP_VERTICAL_SCANLINESSize.xy, scanline_texture_size_inv);
    float auto_dim_factor = levels_autodim_temp;
    vec2 tile_uv_wrap = video_uv * mask_tiles_per_screen;
    vec2 mask_tex_uv = convert_phosphor_tile_uv_wrap_to_tex_uv(
        tile_uv_wrap, mask_tile_start_uv_and_size);
    vec3 phosphor_mask_sample;
        bool sample_orig_luts = get_mask_sample_mode() > 0.5;
    if(sample_orig_luts)
    {
        if(rp_mask_type.x < 0.5)
        {
            phosphor_mask_sample = tex2D_linearize(
                mask_grille_texture_large, mask_tex_uv).rgb;
        }
        else if(rp_mask_type.x < 1.5)
        {
            phosphor_mask_sample = tex2D_linearize(
                mask_slot_texture_large, mask_tex_uv).rgb;
        }
        else
        {
            phosphor_mask_sample = tex2D_linearize(
                mask_shadow_texture_large, mask_tex_uv).rgb;
        }
    }
    else
    {
        phosphor_mask_sample = tex2Dtiled_mask_linearize(
            MASK_RESIZE, mask_tex_uv).rgb;
    }
    vec3 halation_color = tex2D_linearize(
        HALATION_BLUR, halation_tex_uv).rgb;
    vec3 halation_intensity_dim =
        rp_v3(dot(halation_color, rp_v3(auto_dim_factor/3.0)));
    vec3 electron_intensity_dim = mix(scanline_color_dim,halation_intensity_dim,rp_halation_weight.x);
    vec3 phosphor_emission_dim = electron_intensity_dim *
        phosphor_mask_sample;
        vec3 pixel_color = phosphor_emission_dim;
    FragColor = encode_output(vec4(pixel_color, 1.0));
}

