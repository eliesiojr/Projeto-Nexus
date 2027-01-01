package dev.nexusstorage.core;

import static dev.nexusstorage.core.Production.*;

final class ProductionChecks {
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }

    static void run() {
        for (Tier tier: Tier.values()) {
            Provider provider = new Provider(tier);
            int[] totals = new int[4];
            for (int t=0;t<240;t++) {
                provider.tick();
                int target;
                while ((target=provider.dispatch(4, i->true))>=0) totals[target]++;
            }
            for (int n: totals) check(n == 240*tier.lines/tier.ticks);
        }
        Provider p = new Provider(Tier.SINGULARITY);
        p.tick();
        check(p.dispatch(4,i->false)==-1 && p.dispatch(4,i->i==2)==2);
        check(p.dispatch(4,i->true)==3);
        Budget b = new Budget();
        check(b.limit()*20 == 640);
        for(int i=0;i<20;i++) b.adjust(Load.HEADROOM);
        check(b.limit()*20 == 1280);
        check(b.adjust(Load.EXTERNAL_PRESSURE)==62 && b.adjust(Load.NEXUS_OVER_BUDGET)==54);
        check(b.adjust(Load.CRITICAL)==0 && b.adjust(Load.HEADROOM)==4);
        check(new Budget(16).adjust(Load.HEADROOM)==16);
        System.out.println("PASS 6 provider tiers, round robin, blocked destinations and budget transitions");
    }
}
