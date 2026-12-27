package io.github.chronicle.quietbelow.ecology;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static io.github.chronicle.quietbelow.ecology.EcologyTerrain.*;

class EcologySetupPolicyTest {
    private static final EcologyEngine.Setup SETUP = new EcologyEngine.Setup("city", 3, "heart", 4, "minecraft:overworld");
    private static final EcologyEngine.Claim CLAIM = new EcologyEngine.Claim("annex", 7,
            new EcologyEngine.Area(new Pos(0,0,0), new Pos(1,1,1)), false, Map.of());
    @Test void missingRootRepairRequiresLiveMatchingAuthorityAndTheCorrectReplacement() {
        assertTrue(EcologySetupPolicy.rootRepairAllowed(true,false,true,true));
        assertFalse(EcologySetupPolicy.rootRepairAllowed(false,false,true,true));
        assertFalse(EcologySetupPolicy.rootRepairAllowed(true,true,true,true));
        assertFalse(EcologySetupPolicy.rootRepairAllowed(true,false,false,true));
        assertFalse(EcologySetupPolicy.rootRepairAllowed(true,false,true,false));
    }
    @Test void sourceLocksAtConfigurationWhileUnrelatedRegionsRemainEditable() {
        assertNull(EcologySetupPolicy.siteProblem(true, null, null, "city", "city"));
        assertNotNull(EcologySetupPolicy.siteProblem(true, SETUP, null, "city", "city"));
        assertNull(EcologySetupPolicy.siteProblem(true, SETUP, null, "city", "unrelated"));
        assertNotNull(EcologySetupPolicy.assignmentProblem(true, SETUP, null, "quiet_below:source_city"));
        assertNull(EcologySetupPolicy.assignmentProblem(true, SETUP, null, "quiet_below:sculk_takeover"));
    }
    @Test void runningTakeoverMustBeStoppedBeforeItsGeometryOrSelectionChanges() {
        assertNotNull(EcologySetupPolicy.siteProblem(true, SETUP, CLAIM, "city", "annex"));
        assertNotNull(EcologySetupPolicy.assignmentProblem(true, SETUP, CLAIM, "quiet_below:sculk_takeover"));
        var stopped = new EcologyEngine.Claim(CLAIM.site(), CLAIM.revision(), CLAIM.area(), true, CLAIM.cursors());
        assertNull(EcologySetupPolicy.siteProblem(true, SETUP, stopped, "city", "annex"));
        assertNull(EcologySetupPolicy.assignmentProblem(true, SETUP, stopped, "quiet_below:sculk_takeover"));
    }
    @Test void unavailableAuthorityFailsClosedOnlyForAffectedQuietBelowSelections() {
        assertNotNull(EcologySetupPolicy.siteProblem(false, null, null, "city", "city"));
        assertNull(EcologySetupPolicy.siteProblem(false, null, null, "city", "unrelated"));
        assertNotNull(EcologySetupPolicy.assignmentProblem(false, null, null, "quiet_below:source_city"));
        assertNull(EcologySetupPolicy.assignmentProblem(false, null, null, "other:role"));
    }
}
