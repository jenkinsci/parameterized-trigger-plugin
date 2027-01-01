package hudson.plugins.parameterizedtrigger.details;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.model.AbstractProject;
import hudson.model.Item;
import hudson.model.Job;
import hudson.plugins.parameterizedtrigger.BlockableBuildTriggerConfig;
import hudson.plugins.parameterizedtrigger.DynamicProjectAction;
import hudson.plugins.parameterizedtrigger.Messages;
import hudson.plugins.parameterizedtrigger.SubProjectData;
import hudson.plugins.parameterizedtrigger.SubProjectsAction;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import jenkins.model.details.RelatedItem;
import jenkins.model.details.RelatedItemsDetail;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

/**
 * The projects a project triggers, from its "Trigger/call builds on other projects" build steps and its
 * "Trigger parameterized build on other projects" post-build actions.
 */
@Restricted(NoExternalUse.class)
public class SubProjectsDetail extends RelatedItemsDetail {

    public SubProjectsDetail(@NonNull AbstractProject<?, ?> project) {
        super(project);
    }

    @NonNull
    @Override
    protected List<RelatedItem> computeItems() {
        AbstractProject<?, ?> project = (AbstractProject<?, ?>) getObject();
        List<RelatedItem> items = new ArrayList<>();
        for (SubProjectsAction action : project.getActions(SubProjectsAction.class)) {
            for (BlockableBuildTriggerConfig config : action.getConfigs()) {
                String blocking = config.getBlock() == null
                        ? Messages.SubProjectsDetail_NonBlocking()
                        : Messages.SubProjectsDetail_Blocking();
                SubProjectData info = config.getProjectInfo(project);
                addJobs(items, info.getFixed(), Messages.SubProjectsDetail_Static(), blocking);
                addJobs(items, info.getDynamic(), Messages.SubProjectsDetail_Dynamic(), blocking);
                addJobs(items, info.getTriggered(), Messages.SubProjectsDetail_Triggered(), blocking);
                for (String unresolved : info.getUnresolved()) {
                    items.add(new RelatedItem(unresolved, null, "symbol-help-circle")
                            .withSection(Messages.SubProjectsDetail_Unresolved()));
                }
            }
        }
        for (DynamicProjectAction action : project.getActions(DynamicProjectAction.class)) {
            for (String expression : action.getProjects()) {
                items.add(new RelatedItem(expression, null, "symbol-help-circle")
                        .withSection(Messages.SubProjectsDetail_DynamicDownstream()));
            }
        }
        return items;
    }

    private static void addJobs(List<RelatedItem> items, Set<Job> jobs, String section, String blocking) {
        for (Job<?, ?> job : jobs) {
            if (job.hasPermission(Item.READ)) {
                items.add(RelatedItem.of(job).withSection(section).withDescription(blocking));
            }
        }
    }

    @Override
    public String getIconClassName() {
        return "symbol-project-relationship";
    }

    @Override
    public String getDisplayName() {
        int size = getItems().size();
        return size == 1 ? Messages.SubProjectsDetail_One() : Messages.SubProjectsDetail_Many(size);
    }
}
