package io.github.chronicle.quietbelow.ecology;

/** Pure policy shared by subtype availability and the authoritative mutation guards. */
final class EcologySetupPolicy {
    static final String SOURCE="quiet_below:source_city", TAKEOVER="quiet_below:sculk_takeover";
    private EcologySetupPolicy() { }
    static boolean rootRepairAllowed(boolean authorityMatches,boolean ended,boolean missing,boolean replacingWithHeart) {
        return authorityMatches&&!ended&&missing&&replacingWithHeart;
    }
    static String siteProblem(boolean available,EcologyEngine.Setup setup,EcologyEngine.Claim claim,String assignedSource,String site) {
        if(setup!=null&&setup.city().equals(site))return "This source Region was fixed when indexing started. Its bounds and identity cannot change for this network.";
        if(claim!=null&&!claim.complete()&&claim.site().equals(site))return "Stop region takeover before editing or deleting its Region; adopted sculk will remain owned.";
        if(!available&&site.equals(assignedSource))return "Quiet Below setup authority is unavailable; the selected source Region is protected.";
        return null;
    }
    static String assignmentProblem(boolean available,EcologyEngine.Setup setup,EcologyEngine.Claim claim,String purpose) {
        if(!SOURCE.equals(purpose)&&!TAKEOVER.equals(purpose))return null;
        if(!available)return "Quiet Below setup authority is unavailable; assignments cannot be changed.";
        if(SOURCE.equals(purpose)&&setup!=null)return "Source city was fixed when indexing started; it cannot be cleared, moved or refreshed for this network.";
        if(TAKEOVER.equals(purpose)&&claim!=null&&!claim.complete())return "Stop region takeover before changing its selection; adopted sculk will remain owned.";
        return null;
    }
}
