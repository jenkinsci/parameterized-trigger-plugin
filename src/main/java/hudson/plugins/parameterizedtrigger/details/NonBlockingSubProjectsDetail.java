package hudson.plugins.parameterizedtrigger.details;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.model.AbstractProject;
import hudson.model.Item;
import hudson.model.Run;
import hudson.plugins.parameterizedtrigger.BuildInfoExporterAction;
import hudson.plugins.parameterizedtrigger.Messages;
import java.util.ArrayList;
import java.util.List;
import jenkins.model.details.RelatedItem;
import jenkins.model.details.RelatedItemsDetail;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

/**
 * The projects a build triggered without waiting for their builds.
 */
@Restricted(NoExternalUse.class)
public class NonBlockingSubProjectsDetail extends RelatedItemsDetail {

    public NonBlockingSubProjectsDetail(@NonNull Run<?, ?> run) {
        super(run);
    }

    @NonNull
    @Override
    protected List<RelatedItem> computeItems() {
        List<RelatedItem> items = new ArrayList<>();
        BuildInfoExporterAction exporter = getObject().getAction(BuildInfoExporterAction.class);
        if (exporter != null) {
            for (AbstractProject<?, ?> project : exporter.getTriggeredProjects()) {
                if (project != null && project.hasPermission(Item.READ)) {
                    items.add(RelatedItem.of(project));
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
        return size == 1
                ? Messages.NonBlockingSubProjectsDetail_One()
                : Messages.NonBlockingSubProjectsDetail_Many(size);
    }
}
