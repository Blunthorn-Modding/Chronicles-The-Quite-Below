package io.github.chronicle.quietbelow.ecology;

import io.github.chronicle.core.authoring.*;
import io.github.chronicle.core.managed.*;
import io.github.chronicle.core.server.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import java.util.*;

/** Campaign adapters for Core's existing geometry, physical Block sites and global setup tools. */
public final class QuietBelowMapSetup {
    private static final String SOURCE=EcologySetupPolicy.SOURCE, TAKEOVER=EcologySetupPolicy.TAKEOVER;
    private static final String HEART="quiet_below:relic_heart";
    public static final String BIND_HEART="quiet_below:bind_heart";
    private static boolean active;
    private QuietBelowMapSetup() { }
    public static void register() {
        active=PackagedScenarios.mechanicsFor("quiet_below:scenario","quiet_below:mechanics");
        if(!active)return;
        region(SOURCE,"Source city");region(TAKEOVER,"Sculk takeover");
        ManagedBlockSetup.register(new ManagedBlockSetup.Definition(HEART,BIND_HEART,"Use as Relic Heart",new HeartAction()));
        SetupChecks.register("quiet_below:map_setup","Quiet Below",QuietBelowMapSetup::check);
        GameSetupTools.registerConfirmation(QuietBelowEcology.TOOL,"index",source->QuietBelowEcology.indexWarning(source.getServer()));
    }
    private static void region(String purpose,String label) {
        SiteSubtypes.register(new SiteSubtypes.Definition(purpose,label,
                SOURCE.equals(purpose)?"The existing city Region used by sculk ecology. Starting its index fixes its bounds and the Heart; selection alone changes no terrain.":
                        "Select existing sculk for ownership. Run Game setup → Sculk ownership → Take over region separately; selection alone adopts nothing.",
                Set.of(SiteSubtypes.Kind.REGION),new SiteSubtypes.Handler() {
            public boolean assigned(MinecraftServer server,AuthoringSite site) {
                var binding=MapSiteAssignments.bindings(server).get(purpose);return binding!=null&&binding.siteId().equals(site.id());
            }
            public boolean commandEditable(){return true;}
            public String refusal(MinecraftServer server,AuthoringSite site,boolean enabling) {
                String problem=assignmentProblem(server,purpose);if(problem!=null)return problem;
                var binding=MapSiteAssignments.bindings(server).get(purpose);
                if(enabling&&binding!=null&&!binding.siteId().equals(site.id()))return label+" is assigned to Region '"+binding.siteId()+"'. Remove that subtype there first.";
                if(enabling)try{area(site);}catch(RuntimeException error){return message(error);}
                return "";
            }
            public SiteSubtypes.Change change(ServerCommandSource source,AuthoringSite site,boolean enabled)throws Exception {
                String problem=refusal(source.getServer(),site,enabled);if(!problem.isBlank())throw new IllegalStateException(problem);
                if(enabled)MapSiteAssignments.assign(source,purpose,site.id());
                else {if(!assigned(source.getServer(),site))throw new IllegalStateException("This purpose is no longer assigned to the selected Region.");MapSiteAssignments.clear(source,purpose);}
                return SiteSubtypes.Change.APPLIED;
            }
            public String updateLabel(){return "Refresh "+label+" assignment";}
            public String updateRefusal(MinecraftServer server,AuthoringSite site) {
                String problem=refusal(server,site,true);if(!problem.isBlank())return problem;
                var binding=MapSiteAssignments.bindings(server).get(purpose);
                if(binding==null||!binding.siteId().equals(site.id()))return "Assign this purpose to the selected Region first.";
                return binding.siteRevision()==site.revision()?"This assignment already uses the current Region revision.":"";
            }
            public String update(ServerCommandSource source,AuthoringSite site)throws Exception {
                String problem=updateRefusal(source.getServer(),site);if(!problem.isBlank())throw new IllegalStateException(problem);
                MapSiteAssignments.assign(source,purpose,site.id());return label+" now uses this Region's current revision; no terrain changed.";
            }
        }));
    }
    static String siteProblem(MinecraftServer server,String siteId) {
        if(!active)return null;
        var engine=QuietBelowEcology.mapEngine(server);String assigned=null;
        try{var binding=MapSiteAssignments.bindings(server).get(SOURCE);if(binding!=null)assigned=binding.siteId();}
        catch(RuntimeException unavailable){if(engine!=null&&engine.setup()!=null)assigned=engine.setup().city();}
        return EcologySetupPolicy.siteProblem(engine!=null&&engine.failure()==null,engine==null?null:engine.setup(),engine==null?null:engine.claim(),assigned,siteId);
    }
    static String assignmentProblem(MinecraftServer server,String purpose) {
        if(!active)return null;
        var engine=QuietBelowEcology.mapEngine(server);
        return EcologySetupPolicy.assignmentProblem(engine!=null&&engine.failure()==null,engine==null?null:engine.setup(),engine==null?null:engine.claim(),purpose);
    }
    private static EcologyEngine.Area area(AuthoringSite site) {
        if(!(site instanceof AuthoringSite.Region region))throw new IllegalArgumentException("Choose a Region.");
        return new EcologyEngine.Area(new EcologyTerrain.Pos(region.min().x(),region.min().y(),region.min().z()),new EcologyTerrain.Pos(region.max().x(),region.max().y(),region.max().z()));
    }
    private record HeartEvidence(QuietBelowEcology.RootAuthority root,long assignments,long sites,String failure,int count) { }
    private static final class HeartAction implements ManagedBlockSetup.Handler {
        public ManagedBlockSetup.Assessment inspect(ServerCommandSource source,ManagedBlockInstanceView site) {
            var server=source.getServer();var root=QuietBelowEcology.rootAuthority(server);var engine=QuietBelowEcology.mapEngine(server);
            var snapshot=ManagedBlocks.snapshot(server);
            int count=snapshot.types().stream().filter(type->type.typeId().equals(HEART)).mapToInt(ManagedBlockTypeView::count).sum();
            String refusal="";
            if(root.phase()==QuietBelowEcology.RootPhase.UNKNOWN||engine==null)refusal="Quiet Below root authority is unavailable.";
            else if(engine.failure()!=null)refusal="Resolve the ecology hold before changing its Heart: "+engine.failure();
            else if(root.phase()==QuietBelowEcology.RootPhase.ENDED)refusal="The network has ended permanently; a replacement Heart cannot restart it.";
            else if(count!=1)refusal="Exactly one physical Relic Heart must remain. Remove unintended Hearts explicitly, then wait for verification.";
            else if(root.phase()==QuietBelowEcology.RootPhase.BOUND&&(!site.dimension().equals(root.dimension())||!site.position().equals(root.position())))
                refusal="This network's Heart is fixed. Repair only its original dimension and position.";
            var binding=MapSiteAssignments.bindings(server).get(HEART);
            String prior=binding==null?"No root is assigned.":"Current root reference: "+binding.siteId()+" at saved revision "+binding.siteRevision()+".";
            if(binding!=null)try{MapSiteAssignments.resolve(server,HEART);}catch(RuntimeException stale){refusal="The existing Heart assignment is stale; retain its evidence and restore a verified setup backup.";}
            return new ManagedBlockSetup.Assessment(new HeartEvidence(root,MapSiteAssignments.revision(server),AuthoringRuntime.get(server).service().state().revision(),engine==null?"unavailable":engine.failure(),count),
                    prior+" Bind this exact physical Heart without placing another block. Indexing fixes the selected source and Heart for this network.",shortText(refusal));
        }
        public String execute(ServerCommandSource source,ManagedBlockInstanceView site)throws Exception {
            var assessment=inspect(source,site);if(!assessment.refusal().isBlank())throw new IllegalStateException(assessment.refusal());
            var root=QuietBelowEcology.rootAuthority(source.getServer());
            MapSiteAssignments.ensureManagedAnchor(source.getServer(),HEART,HEART,site.dimension(),site.position(),HEART,root.phase()!=QuietBelowEcology.RootPhase.UNBOUND);
            return "Relic Heart bound to this existing physical Block site; no block or terrain was changed.";
        }
    }
    private static List<SetupChecks.Finding> check(MinecraftServer server) {
        var engine=QuietBelowEcology.mapEngine(server);var findings=new ArrayList<SetupChecks.Finding>();
        if(engine==null||engine.failure()!=null)return List.of(error("Authority",engine==null?"Ecology has not loaded.":engine.failure()+" Preserve the setup and restore a verified backup if its pinned source changed."));
        if(engine.ending()!=null)return List.of(info("Network","Ended permanently. Historical settings remain; a new Heart cannot restart this network."));
        for(String purpose:List.of(SOURCE,HEART))try {
            if(MapSiteAssignments.resolve(server,purpose).isEmpty())findings.add(error(SOURCE.equals(purpose)?"Source city":"Relic Heart",SOURCE.equals(purpose)?
                    "Regions → saved city → Choose subtypes → Source city.":"Place the Heart with its item, or Locations → Block sites → physical Heart → Use as Relic Heart."));
        }catch(RuntimeException stale){findings.add(error("Assignment",message(stale)+(SOURCE.equals(purpose)&&engine.setup()==null?
                " Before indexing, use the Region's Refresh assignment action.":" Preserve the pinned setup and restore a verified setup backup; do not reset its history.")));}
        if(!findings.isEmpty())return findings;
        try{QuietBelowEcology.validateMapSetup(server);}catch(RuntimeException invalid){return List.of(error("Root and bounds",message(invalid)));}
        var view=engine.view();
        if(!view.configured())return List.of(error("Source index","Assignments are ready. Game setup → Sculk ecology → Index source city. Starting indexing fixes the source bounds and Heart."));
        if(!view.indexed())return List.of(error("Source index",view.completedChunks()+" / "+view.totalChunks()+" chunks scanned. Keep play non-active and visit the remaining source chunks."));
        if(view.owned()==0)return List.of(error("Empty source",emptySourceRecovery()));
        findings.add(info("Preparation","Source and Heart are valid; source index is complete with "+view.owned()+" owned sculk cells."));
        if(!view.enabled())findings.add(new SetupChecks.Finding("Growth","Deliberately disabled; use Enable growth when ready.",SetupChecks.Severity.WARNING));
        else if(!QuietBelowEcology.playing(server))findings.add(info("Growth","Waiting for occupied active play. Join participation and leave Editing for a gameplay test."));
        else if(view.unresolved()||view.connected()==0)findings.add(new SetupChecks.Finding("Connection","Waiting for loaded, continuous living sculk contact with the Heart.",SetupChecks.Severity.WARNING));
        return findings;
    }
    static String emptySourceRecovery(){return "The completed source index owns no sculk. Add sculk, select Sculk takeover on the same Region, then use Sculk ownership → Take over region while play is non-active. No reset is needed.";}
    private static SetupChecks.Finding error(String label,String text){return new SetupChecks.Finding(label,shortText(text),SetupChecks.Severity.ERROR);}
    private static SetupChecks.Finding info(String label,String text){return new SetupChecks.Finding(label,shortText(text),SetupChecks.Severity.INFO);}
    private static String message(Exception error){return shortText(Objects.requireNonNullElse(error.getMessage(),"Setup authority is unavailable."));}
    private static String shortText(String text){return text.substring(0,Math.min(text.length(),512));}
}
