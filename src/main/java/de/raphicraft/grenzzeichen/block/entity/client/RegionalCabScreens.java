package de.raphicraft.grenzzeichen.block.entity.client;

import de.raphicraft.grenzzeichen.block.entity.client.Br442Screens.Canvas;
import de.raphicraft.grenzzeichen.block.entity.client.Br442Screens.State;

import static de.raphicraft.grenzzeichen.block.entity.client.Br442Screens.*;

final class RegionalCabScreens {
    private static final int DARK = 0xff191f2a, RULE = 0xff9aabb5, WHITE = 0xffe6e5d7;
    private static final int PAPER = 0xffd5d6cb, INK = 0xff30393d, PALE = 0xffb8bdb4;
    // Create supplies normalized effort, not a measured force in kN.
    private static final int ICE_FORCE_SCALE_KN = 300;

    private RegionalCabScreens() {}

    static void iceSpeed(Canvas c, State s) {
        rect(c, 0, 0, 256, 384, DARK);
        double value = s.trainData() ? s.speedKmh() : 0;
        int x = 128, y = 150;
        for (int v = 0; v <= 400; v += 5) {
            double a = Math.toRadians(-135 + 270 * v / 400.);
            double dx = Math.sin(a), dy = -Math.cos(a);
            int r = v % 50 == 0 ? 78 : v % 10 == 0 ? 85 : 90;
            segment(c, x+r*dx, y+r*dy, x+96*dx, y+96*dy, 1.65f, WHITE);
            if (v % 50 == 0) centered(c, Integer.toString(v), x+63*dx, y+63*dy, 1.18f, WHITE);
        }
        double a = Math.toRadians(-135 + 270 * Math.min(value, 400) / 400);
        segment(c, x, y, x+75*Math.sin(a), y-75*Math.cos(a), 3.1f, WHITE);
        centered(c, Long.toString(Math.round(value)), x, y, 1.5f, WHITE);
        centered(c, "km/h", x, 202, 1.1f, RULE);
    }

    static void iceForce(Canvas c, State s) {
        rect(c, 0, 0, 256, 384, DARK);
        double force = s.trainData() ? Math.max(-1, Math.min(1, s.force())) : 0;
        for (int i = -10; i <= 10; i++) {
            double a = Math.toRadians(i*14);
            boolean lit = i != 0 && Integer.signum(i) == Math.signum(force) && Math.abs(i) <= Math.abs(force)*10;
            segment(c, 128+82*Math.sin(a), 150-82*Math.cos(a), 128+98*Math.sin(a), 150-98*Math.cos(a),
                    14, lit ? (i < 0 ? 0xffe6bc61 : 0xff5789cf) : RULE);
            if (i % 2 == 0)
                centered(c, Integer.toString(Math.abs(i) * ICE_FORCE_SCALE_KN / 10),
                        128+66*Math.sin(a), 150-66*Math.cos(a), 1.05f, WHITE);
        }
        centered(c, Math.round(force * ICE_FORCE_SCALE_KN) + " kN", 128, 150, 1.7f, WHITE);
        centered(c, "Bremsen     Zugkraft", 128, 240, 1.14f, WHITE);
        sifaCell(c, 52, 268, 2);
        doorCell(c, s.doorLamp(), 104, 268, 2);
        dbCell(c, 156, 268, 2);
        centered(c, clock(s.clockTicks(), true), 128, 346, 1.1f, RULE);
    }

    static void iceBrake(Canvas c, State s) {
        rect(c, 0, 0, 256, 210, DARK);
        c.text("Bremszustand", 6, 6, .9f, WHITE);
        for (int i = 0; i < 8; i++) {
            int x = 32 + 22*i;
            centered(c, Integer.toString(i+1), x+6, 41, .85f, WHITE);
            rect(c, x, 98, x+12, 144, RULE);
            rect(c, x+1, 99, x+11, 143, DARK);
            rect(c, x+1, 143 - 44*Math.max(0, -s.force()), x+11, 144, 0xff526cca);
        }
        keys(c, 189, DARK, RULE, "Zug", "", "", "Bremse", "", "", "", "");
    }

    static void coradia(Canvas c, State s) {
        rect(c, 0, 0, 256, 210, DARK);
        rect(c, 0, 0, 256, 24, 0xff31383d);
        for (int i = 0; i < 9; i++) {
            rect(c, 3+i*21, 3, 21+i*21, 19, i == 3 ? 0xff345a98 : 0xff495151);
            centered(c, new String[]{"F", "HS", "Tf", "15 kV", "S", "Z", "M", "B", "V"}[i],
                    12+i*21, 11, .65f, WHITE);
        }
        c.text(clock(s.clockTicks(), true), 211, 6, .75f, WHITE);
        centered(c, "Grundbild", 128, 32, 1.0f, WHITE);
        centered(c, "A1       BR 440       A2", 128, 49, .85f, RULE);
        rect(c, 87, 67, 169, 81, RULE);
        rect(c, 89, 69, 167, 79, DARK);
        for (int i = -12; i <= 12; i++) {
            int x = 128 + i*9;
            rect(c, x, 107, x+.85, i%2==0 ? 128 : 120, RULE);
            if (i%2==0) centered(c, Integer.toString(i*25), x, 135, .64f, WHITE);
        }
        double end = 128+s.force()*108;
        rect(c, Math.min(128,end), 103, Math.max(128,end)+.5, 107, s.force()<0 ? 0xffedbb58 : 0xff849ec5);
        centered(c, Math.round(s.speedKmh())+" km/h", 128, 158, 1.85f, WHITE);
        centered(c, "[-.- km/h]", 128, 173, .65f, RULE);
        keys(c, 191, DARK, RULE, "Zug", "HS", "Tf", "M", "B", "L", "FIS", "S");
    }

    static void desiroDoors(Canvas c, State s) {
        paperHeader(c, s, "Grundbild");
        c.text("Zugverband", 12, 31, 1, INK);
        c.text("alle Türen geschlossen", 18, 49, .9f, INK);
        rect(c, 132, 47, 140, 55, PALE);
        if (s.doorLamp()) c.text("x", 133, 46, 1, INK);
        c.text("Trittstufe freigegeben", 18, 65, .9f, INK);
        analogueClock(c, 221, 44, 21, s.clockTicks(), INK, false);
        centered(c, "Teilzug 1", 119, 111, .88f, INK);
        centered(c, "Teilzug 2", 163, 111, .88f, INK);
        c.text("Alle Türen", 12, 137, .85f, INK);
        c.text("geschlossen", 12, 148, .85f, INK);
        c.text("links", 75, 128, .82f, INK);
        c.text("rechts", 75, 154, .82f, INK);
        if (s.doorLamp()) {
            for (int x : new int[]{119, 163}) for (int y : new int[]{134, 158}) {
                segment(c, x-4,y-4,x+4,y+4,1.1f, INK);
                segment(c, x-4,y+4,x+4,y-4,1.1f, INK);
            }
        }
        keys(c, 191, PAPER, INK, "V/A","Hilfe","B&B","","","","Bremse","");
    }

    static void desiroSchedule(Canvas c, State s) {
        paperHeader(c, s, "EBuLa");
        for (int i=0; i<10; i++) rect(c, i*25.6, 199, i*25.6+.5, 210, PALE);
    }

    private static void paperHeader(Canvas c, State s, String title) {
        rect(c, 0, 0, 256, 210, PAPER);
        rect(c, 0, 0, 256, 15, PALE);
        c.text("Zug 642221", 3, 3, .76f, INK);
        c.text(title, 82, 3, .76f, INK);
        c.text(clock(s.clockTicks(), true), 210, 3, .76f, INK);
    }

    static void electrical(Canvas c, State s) {
        electrical(c, s, false);
    }

    static void electrical(Canvas c, State s, boolean numberedClock) {
        rect(c, 0, 0, 256, 210, DARK);
        for (int col=0; col<2; col++) {
            int x = 32+col*70;
            c.text(col==0 ? "kV" : "A", x-4, 6, .9f, WHITE);
            rect(c,x,23,x+.85,144,RULE);
            for (int i=0; i<=12; i++) {
                int y = 144-10*i;
                rect(c,x-4,y,x+7,y+.8,RULE);
                if (i%2==0) centered(c,Integer.toString(col==0 ? 10+i*5/6 : i*50),x-14,y,.68f,WHITE);
            }
            double fraction = col==0 ? .5 : Math.abs(s.force())*(s.force()<0 ? 200 : 450)/600;
            if (s.trainData()) rect(c,x+2,144-120*fraction,x+7,144,0xff75a8bc);
        }
        rect(c, 23, 149, 56, 161, 0xffa83736);
        centered(c,"HS EIN",39,155,.67f,WHITE);
        analogueClock(c,211,45,29,s.clockTicks(),WHITE,numberedClock);
        if (numberedClock)
            centered(c, clock(s.clockTicks(), true), 211, 85, .95f, WHITE);
        keys(c, 188, DARK, RULE, "", "", "", "", "", "Ein", "Z/Br", "");
    }

    static void darkSchedule(Canvas c, State s) {
        rect(c,0,0,256,210,DARK);
        rect(c,0,14,256,15,RULE);
        rect(c,0,21,256,22,RULE);
        rect(c,0,191,256,192,RULE);
        for (int x : new int[]{15,42,87,91,201,232}) rect(c,x,22,x+.8,192,RULE);
        c.text("EBuLa",5,3,.8f,WHITE);
        c.text(clock(s.clockTicks(),true),210,3,.76f,WHITE);
    }

    static void gsm(Canvas c, State s) {
        rect(c,0,0,256,115,DARK);
        rect(c,0,0,256,12,RULE);
        centered(c,clock(s.clockTicks(),true),47,6,.86f,INK);
        centered(c,"GSM-R D",141,6,.9f,INK);
        rect(c,32,12,32.8,94,RULE);
        rect(c,194,12,194.8,94,RULE);
        for (int i=0; i<5; i++) rect(c,195,17+i*14,256,18+i*14,RULE);
        for (int i=0; i<5; i++) rect(c,226+i*4,87-i*3,229+i*4,92,WHITE);
        keys(c,95,DARK,RULE,"Tf","Ruf","Menü","SYS","Zug","FIS","DATA","");
    }

    private static void analogueClock(Canvas c, int x, int y, int r, long ticks, int color, boolean numbered) {
        circle(c,x,y,r,.7f,color);
        for (int i=0; i<12; i++) {
            double a=i*Math.PI/6, dx=Math.sin(a), dy=-Math.cos(a);
            segment(c,x+dx*(r-3),y+dy*(r-3),x+dx*r,y+dy*r,1,color);
            if (numbered)
                centered(c, Integer.toString(i == 0 ? 12 : i), x+dx*(r-8), y+dy*(r-8), .74f, color);
        }
        for (int period : new int[]{12000,1000}) {
            double a=ticks*2*Math.PI/period, len=r*(period==1000 ? .83 : .58);
            segment(c,x,y,x+len*Math.sin(a),y-len*Math.cos(a),1.45f,color);
        }
    }

    private static void keys(Canvas c, int top, int background, int ink, String... names) {
        rect(c,0,top,256,top+.8,ink);
        for (int i=0; i<names.length; i++) {
            int x = 256*i/names.length;
            rect(c,x,top+1,x+1,top+18,ink);
            rect(c,x+1,top+1,x+256/names.length,top+17,background);
            centered(c,names[i],x+128./names.length,top+9,.7f,ink);
        }
    }
}
