"""Verify actual Ogg Vorbis granule positions, mono and playback duration."""
from pathlib import Path
import struct
for name,lo,hi in [('head_ring',4.98,5.0),('limb_pain',.82,.94)]:
    data=(Path(__file__).with_name('sfx')/(name+'.ogg')).read_bytes()
    marker=data.index(b'\x01vorbis')
    assert data[marker+11]==1
    rate=struct.unpack_from('<I',data,marker+12)[0]
    offset=0;last=0
    while offset<len(data):
        assert data[offset:offset+4]==b'OggS'
        granule=struct.unpack_from('<Q',data,offset+6)[0]
        if granule!=2**64-1:last=granule
        n=data[offset+26];offset+=27+n+sum(data[offset+27:offset+27+n])
    assert offset==len(data) and lo<=last/rate<=hi,(name,last/rate)
    print(name,last/rate,'s mono Vorbis')
