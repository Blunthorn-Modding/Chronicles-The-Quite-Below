package io.github.chronicle.quietbelow.ecology;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.*;
import static io.github.chronicle.quietbelow.ecology.EcologyTerrain.*;
import static org.junit.jupiter.api.Assertions.*;

class EcologyMapSetupRecoveryTest {
    @TempDir Path directory;
    private static final Pos HEART=new Pos(0,0,0), SOURCE=new Pos(1,0,0);
    private static final EcologyEngine.Setup PINS=new EcologyEngine.Setup("city",1,"heart",2,"minecraft:overworld");
    private static final EcologyEngine.Area AREA=new EcologyEngine.Area(HEART,new Pos(2,1,0));
    @Test void emptyIndexRecoversThroughExplicitTakeoverWithoutResettingSetup()throws Exception {
        var world=new World();
        try(var journal=new EcologyJournal(directory.resolve("empty.jsonl"))) {
            var engine=new EcologyEngine(journal);engine.configure(PINS,AREA,HEART);index(engine,world);
            assertTrue(engine.view().indexed());assertTrue(engine.cells().isEmpty());
            world.blocks.put(SOURCE,SCULK);engine.noticeContact(SOURCE);
            for(int i=0;i<20;i++){engine.beginTick();engine.index(world);engine.tick(world,true);}
            assertFalse(engine.owns(SOURCE));assertThrows(IllegalStateException.class,()->engine.mode(true));
            assertTrue(QuietBelowMapSetup.emptySourceRecovery().contains("Take over region"));
            engine.claim("city",1,AREA);
            for(int i=0;i<50&&!engine.claim().complete();i++)engine.claimTick(world);
            engine.mode(true);assertTrue(engine.owns(SOURCE));assertTrue(engine.enabled());assertEquals(PINS,engine.setup());
            assertEquals(1,journal.entries().stream().filter(entry->entry.type().equals("CONFIGURE")).count());
            assertEquals(0,world.writes,"Preparation and takeover are metadata-only");
        }
    }
    @Test void additionalTakeoverPreservesAlreadyOwnedRestorationHistory()throws Exception {
        var world=new World();world.blocks.put(SOURCE,SCULK);
        try(var journal=new EcologyJournal(directory.resolve("added.jsonl"))) {
            var engine=new EcologyEngine(journal);engine.configure(PINS,AREA,HEART);index(engine,world);
            var original=engine.cells().getFirst();Pos extra=new Pos(2,0,0);world.blocks.put(extra,SCULK);
            engine.claim("city",1,AREA);
            for(int i=0;i<50&&!engine.claim().complete();i++)engine.claimTick(world);
            assertEquals(original,engine.cells().stream().filter(cell->cell.position().equals(SOURCE)).findFirst().orElseThrow());
            assertTrue(engine.owns(extra));assertEquals(PINS,engine.setup());assertEquals(0,world.writes);
        }
    }
    private static void index(EcologyEngine engine,World world)throws Exception{for(int i=0;i<50&&!engine.view().indexed();i++)engine.index(world);assertTrue(engine.view().indexed());}
    private static final class World implements EcologyTerrain {
        final Map<Pos,State> blocks=new HashMap<>();int writes;
        World(){blocks.put(HEART,new State("quiet_below:relic_heart",Map.of()));}
        public boolean loaded(Pos p){return true;}
        public State get(Pos p){return blocks.getOrDefault(p,AIR);}
        public boolean solidFace(Pos p,int face){return !get(p).air();}
        public boolean substrate(Pos p){return false;}
        public int light(Pos p){return 0;}
        public boolean set(Pos p,State state){writes++;blocks.put(p,state);return true;}
    }
}
