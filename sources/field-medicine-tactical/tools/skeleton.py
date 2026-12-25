"""Antialiased, finger-free end shapes based on the approved medical reference.

Keep original atlas size and nine distinct damage regions. Replace both outline
and interior below the wrist/ankle, not just RGB values within the old alpha.
"""
from PIL import Image, ImageDraw, ImageFilter

S=4

def curve_path(start,segments,mirror=False):
    points=[start]
    for seg in segments:
        if len(seg)==2:
            points.append(seg)
            continue
        x0,y0=points[-1]
        x1,y1,x2,y2,x3,y3=seg
        for k in range(1,17):
            t=k/16;u=1-t
            points.append((u**3*x0+3*u*u*t*x1+3*u*t*t*x2+t**3*x3,
                           u**3*y0+3*u*u*t*y1+3*u*t*t*y2+t**3*y3))
    return [(round((216-x if mirror else x)*S),round(y*S)) for x,y in points]

def smooth_limb(layer,foot,mirror):
    if foot:
        cut=279;fade=8
        outer=((69,279),[(81,279),(80,289),(80,296,81,302,77,306),(73,309,62,309,58,305),(54,301,57,296,64,291),(68,287)])
        inner=((71,282),[(78,282),(77,291),(77,298,79,302,74,304),(69,306,63,305,61,303),(58,300,63,296,68,293),(71,288)])
    else:
        cut=183;fade=10
        outer=((33,183),[(45,183),(44,191),(46,196,48,202,46,207),(44,214,34,214,31,207),(28,202,30,195,32,191)])
        inner=((35,186),[(42,186),(42,192),(44,197,45,203,43,207),(41,210,35,210,33,205),(31,201,33,195,34,192)])
    m=Image.new("L",(216*S,314*S))
    ImageDraw.Draw(m).polygon(curve_path(*outer,mirror),fill=255)
    shadow=m.filter(ImageFilter.GaussianBlur(2*S)).point(lambda p:round(p*.55))
    result=Image.new("RGBA",m.size,(110,110,110,0));result.putalpha(shadow)
    d=ImageDraw.Draw(result)
    d.polygon(curve_path(*outer,mirror),fill=(160,160,160,245))
    d.polygon(curve_path(*inner,mirror),fill=(232,232,232,255))
    result=result.resize((216,314),Image.Resampling.LANCZOS)
    blend=Image.new("L",(216,314));d=ImageDraw.Draw(blend)
    for y in range(cut,314):
        d.line((0,y,215,y),fill=round(255*min(1,(y-cut)/fade)))
    return Image.composite(result,layer,blend)

def patch_skeleton(atlas):
    if atlas.size!=(216,314*9):raise ValueError("unexpected skeleton atlas size")
    original=atlas.convert("RGBA")
    result=original.copy()
    for region in (2,3,4,5):
        y=region*314
        layer=original.crop((0,y,216,y+314))
        updated=smooth_limb(layer,region>=4,region%2==1)
        # Upper bones remain byte-for-byte identical. The end shape is rebuilt.
        cut=279 if region>=4 else 183
        assert layer.crop((0,0,216,cut)).tobytes()==updated.crop((0,0,216,cut)).tobytes()
        assert layer.getchannel("A").crop((0,cut+10,216,314)).tobytes()!=updated.getchannel("A").crop((0,cut+10,216,314)).tobytes()
        result.paste(updated,(0,y))
    for region in (0,1,6,7,8):
        y=region*314
        assert result.crop((0,y,216,y+314)).tobytes()==original.crop((0,y,216,y+314)).tobytes()
    return result
