package hudson.plugins.parameterizedtrigger.details;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import hudson.model.AbstractProject;
import hudson.model.Run;
import hudson.plugins.parameterizedtrigger.ParameterizedTriggerUtils;
import java.util.List;
import jenkins.model.details.Detail;
import jenkins.model.details.DetailFactory;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

/**
 * Shows the subprojects of a project and the subproject builds of a build as details on the new job and build pages.
 */
@Restricted(NoExternalUse.class)
public final class ParameterizedTriggerDetailFactories {

    private ParameterizedTriggerDetailFactories() {}

    private static boolean disabled() {
        return System.getProperty(ParameterizedTriggerUtils.DISABLE_ACTION_VIEWS_KEY) != null;
    }

    @Extension
    public static final class ProjectDetails extends DetailFactory<AbstractProject> {
        @Override
        public Class<AbstractProject> type() {
            return AbstractProject.class;
        }

        @NonNull
        @Override
        public List<? extends Detail> createFor(@NonNull AbstractProject target) {
            return disabled() ? List.of() : List.of(new SubProjectsDetail(target));
        }
    }

    @Extension
    public static final class RunDetails extends DetailFactory<Run> {
        @Override
        public Class<Run> type() {
            return Run.class;
        }

        @NonNull
        @Override
        public List<? extends Detail> createFor(@NonNull Run target) {
            return disabled()
                    ? List.of()
                    : List.of(new SubProjectBuildsDetail(target), new NonBlockingSubProjectsDetail(target));
        }
    }
}
