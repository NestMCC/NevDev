import sys, struct, zipfile, shutil, io
src, dst = sys.argv[1], sys.argv[2]
CLS = 'org/lwjgl/util/shaderc/SPV$Functions.class'
OLD_N, OLD_D = b'apiGetFunctionAddress', b'(Lorg/lwjgl/system/FunctionProvider;Ljava/lang/String;)J'
NEW_N, NEW_D = b'apiGetFunctionAddressOptional', b'(Lorg/lwjgl/system/SharedLibrary;Ljava/lang/String;)J'

def patch(data):
    assert data[:4] == b'\xca\xfe\xba\xbe'
    count = struct.unpack('>H', data[8:10])[0]
    pos = 10
    utf = {}; nat = []
    i = 1
    while i < count:
        tag = data[pos]
        if tag == 1:
            ln = struct.unpack('>H', data[pos+1:pos+3])[0]
            utf[i] = data[pos+3:pos+3+ln]; pos += 3 + ln
        elif tag in (3, 4, 9, 10, 11, 17, 18): pos += 5
        elif tag == 12:
            n, d = struct.unpack('>HH', data[pos+1:pos+5]); nat.append((pos+1, n, d)); pos += 5
        elif tag in (5, 6): pos += 9; i += 1
        elif tag in (7, 8, 16, 19, 20): pos += 3
        elif tag == 15: pos += 4
        else: raise Exception('tag %d' % tag)
        i += 1
    cp_end = pos
    hit = [(p, n, d) for (p, n, d) in nat if utf[n] == OLD_N and utf[d] == OLD_D]
    assert len(hit) == 1, hit
    p, n, d = hit[0]
    new_n_idx, new_d_idx = count, count + 1
    add = b'\x01' + struct.pack('>H', len(NEW_N)) + NEW_N + b'\x01' + struct.pack('>H', len(NEW_D)) + NEW_D
    out = bytearray(data[:cp_end]) + add + data[cp_end:]
    out[8:10] = struct.pack('>H', count + 2)
    out[p:p+4] = struct.pack('>HH', new_n_idx, new_d_idx)
    return bytes(out)

zin = zipfile.ZipFile(src)
zout = zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    buf = zin.read(item.filename)
    if item.filename == CLS:
        buf = patch(buf); print('patched', item.filename)
    zi = zipfile.ZipInfo(item.filename, date_time=item.date_time)
    zi.compress_type = item.compress_type; zi.external_attr = item.external_attr
    zout.writestr(zi, buf)
zout.close()
