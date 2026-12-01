// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p01_tex_uv, v_p01_uv_step, v_p01_il_step_multiple, v_p01_pixel_height_in_scanlines
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_beam_max_shape;
uniform vec4 rp_beam_max_sigma;
uniform vec4 rp_beam_min_shape;
uniform vec4 rp_beam_min_sigma;
uniform vec4 rp_beam_shape_power;
uniform vec4 rp_beam_spot_power;
uniform vec4 rp_convergence_offset_y_b;
uniform vec4 rp_convergence_offset_y_g;
uniform vec4 rp_convergence_offset_y_r;
uniform vec4 rp_interlace_bff;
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


#define levels_autodim_temp (0.5)
#define beam_num_scanlines (3.0)
#define beam_generalized_gaussian (true)
#define beam_antialias_level (1.0)
#define beam_spot_shape_function (0.0)
#define beam_misconvergence (true)
#define pi (3.141592653589)
#define under_half (0.4995)
#define ntsc_gamma (2.2)
#define assume_opaque_alpha (false)
#define linearize_input (true)
#define gamma_encode_output (true)
vec3 get_convergence_offsets_y_vector()
{
    return vec3(rp_convergence_offset_y_r.x, rp_convergence_offset_y_g.x,
        rp_convergence_offset_y_b.x);
}

vec4 erf6(vec4 x)
{
 vec4 one = rp_v4(1.0);
 vec4 sign_x = sign(x);
 vec4 t = one/(one + 0.47047*abs(x));
 vec4 result = one - t*(0.3480242 + t*(-0.0958798 + t*0.7478556))*
  exp(-(x*x));
 return result * sign_x;
}

vec3 erf6( vec3 x)
{
 vec3 one = rp_v3(1.0);
 vec3 sign_x = sign(x);
 vec3 t = one/(one + 0.47047*abs(x));
 vec3 result = one - t*(0.3480242 + t*(-0.0958798 + t*0.7478556))*
  exp(-(x*x));
 return result * sign_x;
}

vec2 erf6( vec2 x)
{
 vec2 one = rp_v2(1.0);
 vec2 sign_x = sign(x);
 vec2 t = one/(one + 0.47047*abs(x));
 vec2 result = one - t*(0.3480242 + t*(-0.0958798 + t*0.7478556))*
  exp(-(x*x));
 return result * sign_x;
}

float erf6( float x)
{
 float sign_x = sign(x);
 float t = 1.0/(1.0 + 0.47047*abs(x));
 float result = 1.0 - t*(0.3480242 + t*(-0.0958798 + t*0.7478556))*
  exp(-(x*x));
 return result * sign_x;
}

vec4 erf( vec4 x)
{
  return erf6(x);
}

vec3 erf( vec3 x)
{
  return erf6(x);
}

vec2 erf( vec2 x)
{
  return erf6(x);
}

float erf( float x)
{
  return erf6(x);
}

vec4 gamma_impl( vec4 s, vec4 s_inv)
{
 vec4 g = rp_v4(1.12906830989);
 vec4 c0 = rp_v4(0.8109119309638332633713423362694399653724431);
 vec4 c1 = rp_v4(0.4808354605142681877121661197951496120000040);
 vec4 e = rp_v4(2.71828182845904523536028747135266249775724709);
 vec4 sph = s + rp_v4(0.5);
 vec4 lanczos_sum = c0 + c1/(s + rp_v4(1.0));
 vec4 base = (sph + g)/e;
 return (rp_pow(base, sph) * lanczos_sum) * s_inv;
}

vec3 gamma_impl( vec3 s, vec3 s_inv)
{
 vec3 g = rp_v3(1.12906830989);
 vec3 c0 = rp_v3(0.8109119309638332633713423362694399653724431);
 vec3 c1 = rp_v3(0.4808354605142681877121661197951496120000040);
 vec3 e = rp_v3(2.71828182845904523536028747135266249775724709);
 vec3 sph = s + rp_v3(0.5);
 vec3 lanczos_sum = c0 + c1/(s + rp_v3(1.0));
 vec3 base = (sph + g)/e;
 return (rp_pow(base, sph) * lanczos_sum) * s_inv;
}

vec2 gamma_impl( vec2 s, vec2 s_inv)
{
 vec2 g = rp_v2(1.12906830989);
 vec2 c0 = rp_v2(0.8109119309638332633713423362694399653724431);
 vec2 c1 = rp_v2(0.4808354605142681877121661197951496120000040);
 vec2 e = rp_v2(2.71828182845904523536028747135266249775724709);
 vec2 sph = s + rp_v2(0.5);
 vec2 lanczos_sum = c0 + c1/(s + rp_v2(1.0));
 vec2 base = (sph + g)/e;
 return (rp_pow(base, sph) * lanczos_sum) * s_inv;
}

float gamma_impl( float s, float s_inv)
{
 float g = 1.12906830989;
 float c0 = 0.8109119309638332633713423362694399653724431;
 float c1 = 0.4808354605142681877121661197951496120000040;
 float e = 2.71828182845904523536028747135266249775724709;
 float sph = s + 0.5;
 float lanczos_sum = c0 + c1/(s + 1.0);
 float base = (sph + g)/e;
 return (rp_pow(base, sph) * lanczos_sum) * s_inv;
}

vec4 ligamma_small_z_impl( vec4 s, vec4 z, vec4 s_inv)
{
 vec4 scale = rp_pow(z, s);
 vec4 sum = s_inv;
 vec4 z_sq = z*z;
 vec4 denom1 = s + rp_v4(1.0);
 vec4 denom2 = 2.0*s + rp_v4(4.0);
 vec4 denom3 = 6.0*s + rp_v4(18.0);
 sum -= z/denom1;
 sum += z_sq/denom2;
 sum -= z * z_sq/denom3;
 return scale * sum;
}

vec3 ligamma_small_z_impl( vec3 s, vec3 z, vec3 s_inv)
{
 vec3 scale = rp_pow(z, s);
 vec3 sum = s_inv;
 vec3 z_sq = z*z;
 vec3 denom1 = s + rp_v3(1.0);
 vec3 denom2 = 2.0*s + rp_v3(4.0);
 vec3 denom3 = 6.0*s + rp_v3(18.0);
 sum -= z/denom1;
 sum += z_sq/denom2;
 sum -= z * z_sq/denom3;
 return scale * sum;
}

vec2 ligamma_small_z_impl( vec2 s, vec2 z, vec2 s_inv)
{
 vec2 scale = rp_pow(z, s);
 vec2 sum = s_inv;
 vec2 z_sq = z*z;
 vec2 denom1 = s + rp_v2(1.0);
 vec2 denom2 = 2.0*s + rp_v2(4.0);
 vec2 denom3 = 6.0*s + rp_v2(18.0);
 sum -= z/denom1;
 sum += z_sq/denom2;
 sum -= z * z_sq/denom3;
 return scale * sum;
}

float ligamma_small_z_impl( float s, float z, float s_inv)
{
 float scale = rp_pow(z, s);
 float sum = s_inv;
 float z_sq = z*z;
 float denom1 = s + 1.0;
 float denom2 = 2.0*s + 4.0;
 float denom3 = 6.0*s + 18.0;
 sum -= z/denom1;
 sum += z_sq/denom2;
 sum -= z * z_sq/denom3;
 return scale * sum;
}

vec4 uigamma_large_z_impl( vec4 s, vec4 z)
{
 vec4 numerator = rp_pow(z, s) * exp(-z);
 vec4 denom = rp_v4(7.0) + z - s;
 denom = rp_v4(5.0) + z - s + (3.0*s - rp_v4(9.0))/denom;
 denom = rp_v4(3.0) + z - s + (2.0*s - rp_v4(4.0))/denom;
 denom = rp_v4(1.0) + z - s + (s - rp_v4(1.0))/denom;
 return numerator / denom;
}

vec3 uigamma_large_z_impl( vec3 s, vec3 z)
{
 vec3 numerator = rp_pow(z, s) * exp(-z);
 vec3 denom = rp_v3(7.0) + z - s;
 denom = rp_v3(5.0) + z - s + (3.0*s - rp_v3(9.0))/denom;
 denom = rp_v3(3.0) + z - s + (2.0*s - rp_v3(4.0))/denom;
 denom = rp_v3(1.0) + z - s + (s - rp_v3(1.0))/denom;
 return numerator / denom;
}

vec2 uigamma_large_z_impl( vec2 s, vec2 z)
{
 vec2 numerator = rp_pow(z, s) * exp(-z);
 vec2 denom = rp_v2(7.0) + z - s;
 denom = rp_v2(5.0) + z - s + (3.0*s - rp_v2(9.0))/denom;
 denom = rp_v2(3.0) + z - s + (2.0*s - rp_v2(4.0))/denom;
 denom = rp_v2(1.0) + z - s + (s - rp_v2(1.0))/denom;
 return numerator / denom;
}

float uigamma_large_z_impl( float s, float z)
{
 float numerator = rp_pow(z, s) * exp(-z);
 float denom = 7.0 + z - s;
 denom = 5.0 + z - s + (3.0*s - 9.0)/denom;
 denom = 3.0 + z - s + (2.0*s - 4.0)/denom;
 denom = 1.0 + z - s + (s - 1.0)/denom;
 return numerator / denom;
}

vec4 normalized_ligamma_impl( vec4 s, vec4 z,
    vec4 s_inv, vec4 gamma_s_inv)
{
 vec4 thresh = rp_v4(0.775075);
 vec4 z_is_large;
 z_is_large.x = (z.x > thresh.x) ? 1.0 : 0.0;
 z_is_large.y = (z.y > thresh.y) ? 1.0 : 0.0;
 z_is_large.z = (z.z > thresh.z) ? 1.0 : 0.0;
 z_is_large.w = (z.w > thresh.w) ? 1.0 : 0.0;
 vec4 large_z = rp_v4(1.0) - uigamma_large_z_impl(s, z) * gamma_s_inv;
 vec4 small_z = ligamma_small_z_impl(s, z, s_inv) * gamma_s_inv;
 vec4 inverse_z_is_large = rp_v4(1.0) - z_is_large;
 return large_z * z_is_large + small_z * inverse_z_is_large;
}

vec3 normalized_ligamma_impl( vec3 s, vec3 z,
    vec3 s_inv, vec3 gamma_s_inv)
{
 vec3 thresh = rp_v3(0.775075);
 vec3 z_is_large;
 z_is_large.x = (z.x > thresh.x) ? 1.0 : 0.0;
 z_is_large.y = (z.y > thresh.y) ? 1.0 : 0.0;
 z_is_large.z = (z.z > thresh.z) ? 1.0 : 0.0;
 vec3 large_z = rp_v3(1.0) - uigamma_large_z_impl(s, z) * gamma_s_inv;
 vec3 small_z = ligamma_small_z_impl(s, z, s_inv) * gamma_s_inv;
 vec3 inverse_z_is_large = rp_v3(1.0) - z_is_large;
 return large_z * z_is_large + small_z * inverse_z_is_large;
}

vec2 normalized_ligamma_impl( vec2 s, vec2 z,
    vec2 s_inv, vec2 gamma_s_inv)
{
 vec2 thresh = rp_v2(0.775075);
 vec2 z_is_large;
 z_is_large.x = (z.x > thresh.x) ? 1.0 : 0.0;
 z_is_large.y = (z.y > thresh.y) ? 1.0 : 0.0;
 vec2 large_z = rp_v2(1.0) - uigamma_large_z_impl(s, z) * gamma_s_inv;
 vec2 small_z = ligamma_small_z_impl(s, z, s_inv) * gamma_s_inv;
 vec2 inverse_z_is_large = rp_v2(1.0) - z_is_large;
 return large_z * z_is_large + small_z * inverse_z_is_large;
}

float normalized_ligamma_impl( float s, float z,
    float s_inv, float gamma_s_inv)
{
 float thresh = 0.775075;
 bool z_is_large = z > thresh;
 float large_z = 1.0 - uigamma_large_z_impl(s, z) * gamma_s_inv;
 float small_z = ligamma_small_z_impl(s, z, s_inv) * gamma_s_inv;
 return large_z * float(z_is_large) + small_z * float(!z_is_large);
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

vec3 get_gaussian_sigma( vec3 color, float sigma_range)
{
    if(beam_spot_shape_function < 0.5)
    {
        return rp_v3(rp_beam_min_sigma.x) + sigma_range *
            rp_pow(color, rp_v3(rp_beam_spot_power.x));
    }
    else
    {
        vec3 color_minus_1 = color - rp_v3(1.0);
        return rp_v3(rp_beam_min_sigma.x) + sigma_range *
            sqrt(rp_v3(1.0) - color_minus_1*color_minus_1);
    }
}

vec3 get_generalized_gaussian_beta( vec3 color,
    float shape_range)
{
    return rp_beam_min_shape.x + shape_range * rp_pow(color, rp_v3(rp_beam_shape_power.x));
}

vec3 scanline_gaussian_integral_contrib( vec3 dist,
    vec3 color, float pixel_height, float sigma_range)
{
    vec3 sigma = get_gaussian_sigma(color, sigma_range);
    vec3 ph_offset = rp_v3(pixel_height * 0.5);
    vec3 denom_inv = 1.0/(sigma*sqrt(2.0));
    vec3 integral_high = erf((dist + ph_offset)*denom_inv);
    vec3 integral_low = erf((dist - ph_offset)*denom_inv);
    return color * 0.5*(integral_high - integral_low)/pixel_height;
}

vec3 scanline_generalized_gaussian_integral_contrib(vec3 dist,
    vec3 color, float pixel_height, float sigma_range,
    float shape_range)
{
    vec3 alpha = sqrt(2.0) * get_gaussian_sigma(color, sigma_range);
    vec3 beta = get_generalized_gaussian_beta(color, shape_range);
    vec3 alpha_inv = rp_v3(1.0)/alpha;
    vec3 s = rp_v3(1.0)/beta;
    vec3 ph_offset = rp_v3(pixel_height * 0.5);
    vec3 gamma_s_inv = rp_v3(1.0)/gamma_impl(s, beta);
    vec3 dist1 = dist + ph_offset;
    vec3 dist0 = dist - ph_offset;
    vec3 integral_high = sign(dist1) * normalized_ligamma_impl(
        s, rp_pow(abs(dist1)*alpha_inv, beta), beta, gamma_s_inv);
    vec3 integral_low = sign(dist0) * normalized_ligamma_impl(
        s, rp_pow(abs(dist0)*alpha_inv, beta), beta, gamma_s_inv);
    return color * 0.5*(integral_high - integral_low)/pixel_height;
}

vec3 scanline_gaussian_sampled_contrib( vec3 dist, vec3 color,
    float pixel_height, float sigma_range)
{
    vec3 sigma = get_gaussian_sigma(color, sigma_range);
    vec3 sigma_inv = rp_v3(1.0)/sigma;
    vec3 inner_denom_inv = 0.5 * sigma_inv * sigma_inv;
    vec3 outer_denom_inv = sigma_inv/sqrt(2.0*pi);
    if(beam_antialias_level > 0.5)
    {
        vec3 sample_offset = rp_v3(pixel_height/3.0);
        vec3 dist2 = dist + sample_offset;
        vec3 dist3 = abs(dist - sample_offset);
        vec3 scale = color/3.0 * outer_denom_inv;
        vec3 weight1 = exp(-(dist*dist)*inner_denom_inv);
        vec3 weight2 = exp(-(dist2*dist2)*inner_denom_inv);
        vec3 weight3 = exp(-(dist3*dist3)*inner_denom_inv);
        return scale * (weight1 + weight2 + weight3);
    }
    else
    {
        return color*exp(-(dist*dist)*inner_denom_inv)*outer_denom_inv;
    }
}

vec3 scanline_generalized_gaussian_sampled_contrib(vec3 dist,
    vec3 color, float pixel_height, float sigma_range,
    float shape_range)
{
    vec3 alpha = sqrt(2.0) * get_gaussian_sigma(color, sigma_range);
    vec3 beta = get_generalized_gaussian_beta(color, shape_range);
    vec3 alpha_inv = rp_v3(1.0)/alpha;
    vec3 beta_inv = rp_v3(1.0)/beta;
    vec3 scale = color * beta * 0.5 * alpha_inv /
        gamma_impl(beta_inv, beta);
    if(beam_antialias_level > 0.5)
    {
        vec3 sample_offset = rp_v3(pixel_height/3.0);
        vec3 dist2 = dist + sample_offset;
        vec3 dist3 = abs(dist - sample_offset);
        vec3 weight1 = exp(-rp_pow(abs(dist*alpha_inv), beta));
        vec3 weight2 = exp(-rp_pow(abs(dist2*alpha_inv), beta));
        vec3 weight3 = exp(-rp_pow(abs(dist3*alpha_inv), beta));
        return scale/3.0 * (weight1 + weight2 + weight3);
    }
    else
    {
        return scale * exp(-rp_pow(abs(dist*alpha_inv), beta));
    }
}

vec3 scanline_contrib(vec3 dist, vec3 color,
    float pixel_height, float sigma_range, float shape_range)
{
    if(beam_generalized_gaussian)
    {
        if(beam_antialias_level > 1.5)
        {
            return scanline_generalized_gaussian_integral_contrib(
                dist, color, pixel_height, sigma_range, shape_range);
        }
        else
        {
            return scanline_generalized_gaussian_sampled_contrib(
                dist, color, pixel_height, sigma_range, shape_range);
        }
    }
    else
    {
        if(beam_antialias_level > 1.5)
        {
            return scanline_gaussian_integral_contrib(
                dist, color, pixel_height, sigma_range);
        }
        else
        {
            return scanline_gaussian_sampled_contrib(
                dist, color, pixel_height, sigma_range);
        }
    }
}

vec2 get_last_scanline_uv( vec2 tex_uv, vec2 tex_size,
    vec2 texture_size_inv, vec2 il_step_multiple,
    float FrameCount, out float dist)
{
    float field_offset = floor(il_step_multiple.y * 0.75) *
        mod(FrameCount + float(rp_interlace_bff.x),2.0);
    vec2 curr_texel = tex_uv * tex_size;
    vec2 prev_texel_num = floor(curr_texel - rp_v2(under_half));
    float wrong_field = mod(prev_texel_num.y + field_offset,il_step_multiple.y);
    vec2 scanline_texel_num = prev_texel_num - vec2(0.0, wrong_field);
    vec2 scanline_texel = scanline_texel_num + rp_v2(0.5);
    vec2 scanline_uv = scanline_texel * texture_size_inv;
    dist = (curr_texel.y - scanline_texel.y)/il_step_multiple.y;
    return scanline_uv;
}

void main()
{    vec2 tex_uv = v_p01_tex_uv;
    vec2 uv_step = v_p01_uv_step;
    vec2 il_step_multiple = v_p01_il_step_multiple;
    float pixel_height_in_scanlines = v_p01_pixel_height_in_scanlines;

    vec2 texture_size_ = RP_SourceSize.xy;
    vec2 texture_size_inv = 1.0/texture_size_;
    float FrameCount = float(rp_frame.x);
    float ph = pixel_height_in_scanlines;
    float dist;
    vec2 scanline_uv = get_last_scanline_uv(tex_uv, texture_size_,
        texture_size_inv, il_step_multiple, FrameCount, dist);
    vec2 v_step = vec2(0.0, uv_step.y);
    vec3 scanline2_color = tex2D_linearize(Source, scanline_uv).rgb;
    vec3 scanline3_color =
        tex2D_linearize(Source, scanline_uv + v_step).rgb;
    vec3 scanline0_color, scanline1_color, scanline4_color, scanline5_color,
        scanline_outside_color;
    float dist_round;
    if(beam_num_scanlines > 5.5)
    {
        scanline1_color =
            tex2D_linearize(Source, scanline_uv - v_step).rgb;
        scanline4_color =
            tex2D_linearize(Source, scanline_uv + 2.0 * v_step).rgb;
        scanline0_color =
            tex2D_linearize(Source, scanline_uv - 2.0 * v_step).rgb;
        scanline5_color =
            tex2D_linearize(Source, scanline_uv + 3.0 * v_step).rgb;
    }
    else if(beam_num_scanlines > 4.5)
    {
        scanline1_color =
            tex2D_linearize(Source, scanline_uv - v_step).rgb;
        scanline4_color =
            tex2D_linearize(Source, scanline_uv + 2.0 * v_step).rgb;
        dist_round = rp_round(dist);
        vec2 sample_0_or_5_uv_off =
            mix(-2.0 * v_step,3.0 * v_step,dist_round);
        scanline_outside_color = tex2D_linearize(
            Source, scanline_uv + sample_0_or_5_uv_off).rgb;
    }
    else if(beam_num_scanlines > 3.5)
    {
        scanline1_color =
            tex2D_linearize(Source, scanline_uv - v_step).rgb;
        scanline4_color =
            tex2D_linearize(Source, scanline_uv + 2.0 * v_step).rgb;
    }
    else if(beam_num_scanlines > 2.5)
    {
        dist_round = rp_round(dist);
        vec2 sample_1or4_uv_off =
            mix(-v_step,2.0 * v_step,dist_round);
        scanline_outside_color = tex2D_linearize(
            Source, scanline_uv + sample_1or4_uv_off).rgb;
    }
    vec3 dist2 = rp_v3(dist);
    if(beam_misconvergence)
    {
        vec3 convergence_offsets_vert_rgb =
            get_convergence_offsets_y_vector();
        dist2 = rp_v3(dist) - convergence_offsets_vert_rgb;
    }
 float sigma_range = max(rp_beam_max_sigma.x, rp_beam_min_sigma.x) -
        rp_beam_min_sigma.x;
 float shape_range = max(rp_beam_max_shape.x, rp_beam_min_shape.x) -
        rp_beam_min_shape.x;
    vec3 scanline2_contrib = scanline_contrib(dist2,
        scanline2_color, ph, sigma_range, shape_range);
    vec3 scanline3_contrib = scanline_contrib(abs(vec3(1.0,1.0,1.0) - dist2),
        scanline3_color, ph, sigma_range, shape_range);
    vec3 scanline_intensity = scanline2_contrib + scanline3_contrib;
    if(beam_num_scanlines > 5.5)
    {
        vec3 scanline0_contrib =
            scanline_contrib(dist2 + vec3(2.0,2.0,2.0), scanline0_color,
                ph, sigma_range, shape_range);
        vec3 scanline1_contrib =
            scanline_contrib(dist2 + vec3(1.0,1.0,1.0), scanline1_color,
                ph, sigma_range, shape_range);
        vec3 scanline4_contrib =
            scanline_contrib(abs(vec3(2.0,2.0,2.0) - dist2), scanline4_color,
                ph, sigma_range, shape_range);
        vec3 scanline5_contrib =
            scanline_contrib(abs(rp_v3(3.0) - dist2), scanline5_color,
                ph, sigma_range, shape_range);
        scanline_intensity += scanline0_contrib + scanline1_contrib +
            scanline4_contrib + scanline5_contrib;
    }
    else if(beam_num_scanlines > 4.5)
    {
        vec3 scanline1_contrib =
            scanline_contrib(dist2 + vec3(1.0,1.0,1.0), scanline1_color,
                ph, sigma_range, shape_range);
        vec3 scanline4_contrib =
            scanline_contrib(abs(vec3(2.0,2.0,2.0) - dist2), scanline4_color,
                ph, sigma_range, shape_range);
        vec3 dist0or5 = mix(dist2 + vec3(2.0,2.0,2.0),vec3(3.0,3.0,3.0) - dist2,dist_round);
        vec3 scanline0or5_contrib = scanline_contrib(
            dist0or5, scanline_outside_color, ph, sigma_range, shape_range);
        scanline_intensity += scanline1_contrib + scanline4_contrib +
            scanline0or5_contrib;
    }
    else if(beam_num_scanlines > 3.5)
    {
        vec3 scanline1_contrib =
            scanline_contrib(dist2 + vec3(1.0,1.0,1.0), scanline1_color,
                ph, sigma_range, shape_range);
        vec3 scanline4_contrib =
            scanline_contrib(abs(vec3(2.0,2.0,2.0) - dist2), scanline4_color,
                ph, sigma_range, shape_range);
        scanline_intensity += scanline1_contrib + scanline4_contrib;
    }
    else if(beam_num_scanlines > 2.5)
    {
        vec3 dist1or4 = mix(dist2 + vec3(1.0,1.0,1.0),vec3(2.0,2.0,2.0) - dist2,dist_round);
        vec3 scanline1or4_contrib = scanline_contrib(
            dist1or4, scanline_outside_color, ph, sigma_range, shape_range);
        scanline_intensity += scanline1or4_contrib;
    }
    FragColor = encode_output(vec4(scanline_intensity * levels_autodim_temp, 1.0));
}

