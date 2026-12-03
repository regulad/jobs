// ltex-plus: the folder of jobs for the LTeX+ projects, and its jobs.
folder('ltex-plus') {
  description("Builds of the LTeX+ projects with regulad's pull requests that they haven't merged yet, deployed to Nexus's maven-snapshots at repo.regulad.xyz.")
}

// Each job builds a combo branch of regulad's fork of its project and deploys
// the build as a snapshot, as svc-patched-ci, a credential in Jenkins's own
// store. Each run reads its pipeline from this repository's main branch.
//
// Their trigger, as their Jenkinsfiles declare it. Each seed run writes a job
// anew, without what its runs added, so a trigger only the Jenkinsfile declares
// would be gone after the seed, with no run left to bring it back.
[
  'lsp-cli-plus': "lsp-cli-plus with regulad's unmerged pull requests, built from a combo branch of https://github.com/regulad/lsp-cli-plus and deployed to Nexus's maven-snapshots.",
  'ltex-ls-plus': "LTeX+ LS with regulad's unmerged pull requests, built from a combo branch of https://github.com/regulad/ltex-ls-plus and deployed to Nexus's maven-snapshots."
].each { repository, text ->
  pipelineJob("ltex-plus/${repository}") {
    description(text)
    properties {
      pipelineTriggers {
        triggers {
          pollSCM {
            scmpoll_spec('H * * * *')
          }
        }
      }
    }
    definition {
      cpsScm {
        scm {
          git {
            remote {
              url('https://github.com/regulad/jobs.git')
            }
            branch('*/main')
          }
        }
        scriptPath("pipelines/ltex-plus/${repository}/Jenkinsfile")
        lightweight(true)
      }
    }
  }
}
