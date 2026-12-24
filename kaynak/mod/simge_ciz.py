# 16x16 renkli menü simgeleri (kendi çizimimiz)
from PIL import Image
P={'.':(0,0,0,0),'k':(28,22,26,255),'h':(74,44,26,255),'H':(104,64,36,255),'s':(232,178,134,255),'S':(205,146,104,255),'w':(255,255,255,255),'b':(60,92,190,255),'r':(214,58,52,255),'R':(150,32,38,255),'t':(52,178,170,255),'T':(34,128,130,255),
'y':(250,214,110,255),'Y':(224,168,60,255),'n':(120,78,44,255),'N':(168,114,64,255),'c':(120,196,250,255),'C':(172,224,255,255),'g':(92,180,72,255),'G':(58,130,56,255),'m':(112,120,142,255),'M':(238,244,252,255),
'l':(244,232,214,255),'L':(206,184,160,255),'p':(246,142,160,255),'q':(212,98,124,255),'d':(96,102,116,255),'e':(158,166,182,255),'f':(214,220,232,255),'a':(98,206,255,255),'z':(222,190,90,255),'Z':(176,140,52,255)}
S={'skin':["................","...kkkkkkkkk....","...khHHHHHhk....","...khhHHhhhk....","...khsssssHk....","...kwbsssbwk....","...ksssSsssk....","...kSsRRssSk....",".kkkkSSSSSkkkk..",".kRkttttttTkRk..","kRrkttttttTkrRk.","kRrksttttTskrRk.","kRrkskkkkkskrRk.","kRrrkkkkkkkrrRk.",".kkkk.....kkkk..","................"],
'arkadas':["................","......kkkkkkkk..","......kyyyyyYk..",".kkkkkkkyyyyYk..",".khHHHHhkssssk..",".khhHhhhkwgsgk..",".khsssshksssSk..",".kwbssbwksRsSk..",".kssSsssksSSSk..",".kSsRRsSkkkkkkk.",".kkSSSSkkrrrrRk.","kkkkkkkkkkrrrRk.","kttttttTTkrrrRk.","kttttttTTkrrrRk.","kkkkkkkkkkkkkkk.","................"],
'sahne':["................","kkkkkkkkkkkkkkkk","kNNNNNNNNNNNNNnk","kNkkkkkkkkkkkknk","kNkcccccccyyCknk","kNkcCCcccyyyyknk","kNkccccccCyyCknk","kNkcccMcccccCknk","kNkccMMMccmcCknk","kNkcmmMmmmmmcknk","kNkmmmmmmmmmmknk","kNkgggggmmgggknk","kNkGgggggggGGknk","kNkkkkkkkkkkkknk","knnnnnnnnnnnnnnk","kkkkkkkkkkkkkkkk"],
'pati':["................","....kkk..kkk....","...klllkklllk...","...klpLkklpLk...",".kkklpLkklpLkkk.","klllklkkkklklllk","klpLkkkkkkkklpLk","klpLkkllllkklpLk",".kLkkllllllkkLk.","..kkllppppllkk..","...klppppppLk...","...klpppppqLk...","...klqpppqqLk...","...kLLqqqLLLk...","....kkkkkkkk....","................"],
'ses':["................",".......kk.......","......kfk....kk.",".....kffk..k..kk",".kkkkfffk.kak.ka","kdeekfffk..kakka","kdeefffek...kaka","kdeefffek...kaka","kdeefffek...kaka","kdeefffek...kaka","kdeekffek..kakka",".kkkkeeek.kak.ka",".....keek..k..kk","......kek....kk.",".......kk.......","................"],
'sessiz':["................",".......kk.......","......kfk.......",".....kffk.......",".kkkkfffkkk..kk.","kdeekfffkrrkkrrk","kdeefffekkrrrrk.","kdeefffek.krrk..","kdeefffek.krrk..","kdeefffekkrrrrk.","kdeekffekrrkkrrk",".kkkkeeekkk..kk.",".....keek.......","......kek.......",".......kk.......","................"]}
import os
o='yeni/kaynak/assets/cinarmenu/textures/simge';os.makedirs(o,exist_ok=True);on=Image.new('RGBA',(6*180,180),(42,42,48,255))
for i,(n,a) in enumerate(S.items()):
    assert len(a)==16 and all(len(x)==16 for x in a),(n,len(a),[len(x) for x in a])
    im=Image.new('RGBA',(16,16));im.putdata([P[c] for x in a for c in x])
    if n=='ses':
        for x in range(10,16):
            for y in range(16):im.putpixel((x,y),(0,0,0,0)) if im.getpixel((x,y))==P['a'] or x>10 or y in(5,10) else None
        for x,y in((11,5),(12,6),(12,7),(12,8),(12,9),(11,10)):im.putpixel((x,y),P['a'])
        for x,y in((13,3),(14,4),(15,5),(15,6),(15,7),(15,8),(15,9),(15,10),(14,11),(13,12)):im.putpixel((x,y),P['C'])
    im.save(f'{o}/{n}.png');b=im.resize((160,160),0);on.paste(b,(i*180+10,10),b)
on.save('/tmp/simge.png')
