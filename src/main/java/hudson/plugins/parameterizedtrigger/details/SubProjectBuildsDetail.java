package hudson.plugins.parameterizedtrigger.details;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.model.AbstractBuild;
import hudson.model.Item;
import hudson.model.Run;
import hudson.plugins.parameterizedtrigger.BuildInfoExporterAction;
import hudson.plugins.parameterizedtrigger.DynamicBuildAction;
import hudson.plugins.parameterizedtrigger.Messages;
import java.util.ArrayList;
import java.util.List;
import jenkins.model.details.RelatedItem;
import jenkins.model.details.RelatedItemsDetail;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

/**
 * The builds a build triggered and waited for, and those its "Trigger parameterized build on other projects"
 * post-build actions triggered from dynamic project names.
 */
@Restricted(NoExternalUse.class)
public class SubProjectBuildsDetail extends RelatedItemsDetail {

    public SubProjectBuildsDetail(@NonNull Run<?, ?> run) {
        super(run);
    }

    @NonNull
    @Override
    protected List<RelatedItem> computeItems() {
        List<RelatedItem> items = new ArrayList<>();
        BuildInfoExporterAction exporter = getObject().getAction(BuildInfoExporterAction.class);
        if (exporter != null) {
            for (AbstractBuild<?, ?> build : exporter.getTriggeredBuilds()) {
                if (build != null && build.getParent().hasPermission(Item.READ)) {
                    items.add(RelatedItem.of(build));
                }
            }
        }
        for (DynamicBuildAction action : getObject().getActions(DynamicBuildAction.class)) {
            for (AbstractBuild<?, ?> build : action.getBuilds()) {
                if (build.getParent().hasPermission(Item.READ)) {
                    items.add(RelatedItem.of(build).withSection(Messages.SubProjectsDetail_DynamicDownstream()));
                }
            }
        }
        return items;
    }

    @Override
    public String getIconClassName() {
        return "symbol-project-relationship";
    }

    @Override
    public String getDisplayName() {
        int size = getItems().size();
        return size == 1 ? Messages.SubProjectBuildsDetail_One() : Messages.SubProjectBuildsDetail_Many(size);
    }
}
