package hudson.plugins.parameterizedtrigger.DynamicProjectAction

import jenkins.model.experimentalflags.UserExperimentalFlag

import static hudson.plugins.parameterizedtrigger.ParameterizedTriggerUtils.DISABLE_ACTION_VIEWS_KEY

if (System.getProperty(DISABLE_ACTION_VIEWS_KEY) != null) {
    return
}

// the new job page shows these as details
if (UserExperimentalFlag.getFlagValueForCurrentUser("jenkins.model.experimentalflags.NewJobPageUserExperimentalFlag")) {
    return
}

def acts = my.projects
if (!acts.empty) {
    h2(_("Dynamic downstream projects"))
    my.projects.each { project ->
        ul(style: "list-style-type: none;") {
            li {
                text(project)
            }
        }
    }
}
