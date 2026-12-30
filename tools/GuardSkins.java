import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import javax.imageio.ImageIO;

/** Original 128 x 64 uniform atlases. Run from the project root with java tools/GuardSkins.java. */
public class GuardSkins {
    record Kit(String role, int cloth, int camo, int plate, int trim, int glass, int face, int cap) {}
    static final Kit[] KITS = {
        new Kit("crossbow", 0x536345,0x354337,0x293533,0xbed276,0x79c6be,0xab7250,0x485a39),
        new Kit("patrol", 0xb69b6b,0x806945,0x625441,0x4ab4a9,0x8ddcec,0x8c4f33,0x9e865a),
        new Kit("marksman",0x6e7652,0x393e2d,0x343b2a,0x9bb55e,0x98f053,0xc58a5d,0x65703c),
        new Kit("breacher",0x4b5061,0x29303d,0x202634,0xff8c32,0xffb946,0xb78056,0x343b4c),
        new Kit("heavy",0x3e454c,0x202931,0x485260,0xc54230,0xff5938,0x905638,0x343b45),
        new Kit("commander",0x354c57,0x283641,0x1c2834,0xffcc66,0x486378,0xd39872,0xaa3239)
    };

    static final int BLACK=0x14191c, RUBBER=0x23292a, STEEL=0x919999, WHITE=0xf5ebcf;
    final BufferedImage skin = new BufferedImage(128,64,BufferedImage.TYPE_INT_ARGB);
    final Random rng;
    final Kit k;

    GuardSkins(Kit k) {
        this.k = k;
        rng = new Random(k.role.hashCode());
    }

    static int tone(int c, int shift) {
        int out=0;
        for(int i=0;i<24;i+=8) out |= Math.clamp(((c>>i)&255)+shift,0,255)<<i;
        return out;
    }

    void rect(int x,int y,int w,int h,int c) {
        for(int i=x;i<x+w;i++) for(int j=y;j<y+h;j++) skin.setRGB(i,j,0xff000000|c);
    }

    void cloth(int x,int y,int w,int h,int base,int patch) {
        rect(x,y,w,h,base);
        for(int i=0;i<w*h/9;i++)
            rect(x+rng.nextInt(w-2),y+rng.nextInt(h-1),1+rng.nextInt(3),1+rng.nextInt(2),patch);
        for(int i=x;i<x+w;i++) for(int j=y;j<y+h;j++)
            rect(i,j,1,1,tone(skin.getRGB(i,j),rng.nextInt(15)-7));
    }

    // Standard limb UVs share the same left and right fabric.
    void uniform() {
        cloth(0,0,56,32,k.cloth,k.camo);
        rect(0,0,32,16,RUBBER);
        boolean open=k.role.equals("commander") || k.role.equals("patrol");
        if(open) {
            cloth(0,8,32,8,k.face,tone(k.face,-10));
            rect(24,8,8,6,0x35271f);
            rect(0,8,6,4,0x35271f);
            rect(18,8,6,4,0x35271f);
            rect(8,14,8,2,tone(k.face,-43));
            rect(10,14,4,1,tone(k.face,-25));
        } else {
            for(int y=9;y<16;y+=2) rect(0,y,32,1,0x1c2223);
            rect(9,10,6,3,k.face);
            rect(10,13,4,1,0x404547);
        }
        for(int i:new int[]{9,13}) {
            rect(i,10,2,1,0x3b261b);
            rect(i,11,2,1,WHITE);
            rect(i==9?10:13,11,1,1,BLACK);
        }
        rect(11,12,2,1,tone(k.face,-32));
        rect(0,26,16,1,k.plate);
        rect(0,28,16,4,RUBBER);
        rect(0,31,16,1,BLACK);
        rect(4,29,4,1,0x51534c);
        rect(40,28,16,4,RUBBER);
        rect(40,30,16,1,BLACK);
        rect(40,26,16,1,k.plate);
        rect(16,26,24,2,BLACK);
    }

    void equipment() {
        cloth(0,32,24,14,k.plate,tone(k.plate,7));
        for(int i:new int[]{4,10,16,22}) rect(i,36,2,9,tone(k.plate,-12));
        rect(6,37,4,2,BLACK);
        rect(7,37,2,1,k.trim);
        rect(17,38,5,1,k.trim);
        for(int i=0;i<3;i++) rect(4,40+i*2,8,1,tone(k.plate,14));
        rect(26,32,9,10,k.camo);
        rect(26,33,9,1,tone(k.plate,28));
        rect(27,34,2,1,BLACK);
        rect(0,48,24,6,BLACK);
        rect(0,52,24,1,0x373a35);
        rect(7,52,2,2,STEEL);
        cloth(40,32,24,14,k.cloth,k.camo);
        rect(40,38,24,1,BLACK);
        rect(40,42,24,1,k.plate);
        for(int i:new int[]{45,50,57,62}) rect(i,36,1,10,k.plate);
        rect(58,39,4,2,k.trim);
        cloth(64,32,16,8,k.plate,tone(k.plate,9));
        rect(64,36,16,1,tone(k.plate,28));
        rect(64,37,16,1,k.trim);
        if(k.role.equals("commander")) rect(64,36,16,2,k.trim);
        rect(64,44,16,6,k.camo);
        rect(64,48,16,1,k.trim);
        rect(65,49,2,1,k.trim);
        rect(77,49,2,1,k.trim);
        cloth(84,32,11,7,k.plate,BLACK);
        rect(85,33,4,1,tone(k.plate,22));
        rect(86,34,2,1,k.camo);
        rect(100,32,4,9,BLACK);
        rect(100,33,4,1,k.trim);
        rect(104,32,18,12,k.camo);
        rect(105,33,3,3,k.plate);
        rect(105,34,3,1,k.trim);
        if(k.role.equals("marksman")) cloth(104,32,18,12,k.cap,k.camo);
        cloth(90,44,32,9,k.cloth,k.camo);
    }

    void helmet() {
        boolean officer=k.role.equals("commander");
        cloth(64,0,42,16,k.cap,officer?tone(k.cap,-9):k.camo);
        int brim=k.role.equals("heavy")?14:k.role.equals("marksman")?13:
                k.role.equals("patrol") || officer?11:12;
        rect(64,brim,42,1,tone(k.cap,-25));
        if(!officer) {
            rect(66,brim-1,4,1,k.trim);
            rect(96,brim-1,4,1,k.trim);
            rect(76,brim-2,4,2,k.plate);
            rect(77,brim-2,2,1,STEEL);
        }
        rect(64,54,30,8,k.cap);
        rect(64,58,30,1,tone(k.cap,-22));
        rect(64,18,28,7,BLACK);
        int width = k.role.equals("heavy")?10:k.role.equals("breacher")?9:8;
        rect(65,19,width,1,tone(k.glass,-58));
        rect(66,20,width-2,1,k.glass);
        rect(66,19,2,1,tone(k.glass,28));
        rect(67,20,1,1,tone(k.glass,60));
        if(width==8) rect(68,20,2,1,BLACK);
        rect(94,18,13,8,k.plate);
        rect(97,21,3,3,BLACK);
        rect(98,22,1,1,k.glass);
        rect(97,21,1,1,WHITE);
        rect(108,20,14,7,officer?k.trim:BLACK);
        if(!officer) {
            rect(110,22,4,3,k.plate);
            rect(111,22,2,3,BLACK);
            rect(111,23,2,1,STEEL);
        } else rect(109,21,1,1,WHITE);
    }

    public static void main(String[] args) throws Exception {
        var path = Path.of("src/main/resources/assets/wartornextraction/textures/entity");
        Files.createDirectories(path);
        for(Kit kit:KITS) {
            GuardSkins job=new GuardSkins(kit);
            job.uniform();
            job.equipment();
            job.helmet();
            ImageIO.write(job.skin,"png",path.resolve("guard_"+kit.role+".png").toFile());
        }
    }
}
