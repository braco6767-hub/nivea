package com.example.winmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

import java.util.*;

public class WinMod implements ModInitializer {
    public static final Identifier TOGGLE = new Identifier("winmod", "toggle");
    public static boolean hostWins = false;
    public static final ArrayDeque<Integer> queue = new ArrayDeque<>();
    private static final Random RNG = new Random();

    @Override
    public void onInitialize() {
        ServerPlayNetworking.registerGlobalReceiver(TOGGLE, (server, player, handler, buf, sender) ->
            server.execute(() -> {
                hostWins = !hostWins;   // prvi K = host pobeđuje
                newRound();
            }));
    }

    public static void newRound() {
        queue.clear();
        queue.addAll(generate(hostWins));
    }

    // karta 0..51: rank = c % 13 + 1 (1 = as, 11-13 = 10)
    static int value(int c) {
        int r = c % 13 + 1;
        if (r == 1) return 11;
        return Math.min(r, 10);
    }

    static int total(List<Integer> hand) {
        int sum = 0, aces = 0;
        for (int c : hand) {
            sum += value(c);
            if (c % 13 == 0) aces++;
        }
        while (sum > 21 && aces > 0) { sum -= 10; aces--; }
        return sum;
    }

    static List<Integer> generate(boolean wantHostWin) {
        while (true) {
            List<Integer> deck = new ArrayList<>();
            for (int i = 0; i < 52; i++) {
                if (i % 13 == 1) continue;   // nema dvojki
                deck.add(i);
            }
            Collections.shuffle(deck, RNG);

            List<Integer> p = new ArrayList<>(), h = new ArrayList<>();
            int idx = 0;
            p.add(deck.get(idx++));
            h.add(deck.get(idx++));
            p.add(deck.get(idx++));
            h.add(deck.get(idx++));

            while (total(p) < 17) p.add(deck.get(idx++));
            boolean hostWon;
            if (total(p) > 21) {
                hostWon = true;
            } else {
                while (total(h) < 17) h.add(deck.get(idx++));
                int pt = total(p), ht = total(h);
                if (ht > 21) hostWon = false;
                else if (ht == pt) continue;
                else hostWon = ht > pt;
            }
            if (hostWon == wantHostWin) return new ArrayList<>(deck.subList(0, idx));
        }
    }
}
