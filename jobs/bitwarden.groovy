// bitwarden: the folder of jobs for Bitwarden's projects, and its jobs.
folder('bitwarden') {
  description("Packages of Bitwarden's projects, which Nexus at repo.regulad.xyz serves.")
}

// Bitwarden desktop's releases into Nexus's bitwarden-clients repositories, as
// svc-bitwarden-clients-ci, a credential in Jenkins's own store. Each run reads
// its pipeline from this repository's main branch.
pipelineJob('bitwarden/clients') {
  description("Bitwarden desktop's packages, from https://github.com/bitwarden/clients, into Nexus's bitwarden-clients repositories.")
  // As its Jenkinsfile declares it, so that even the job's first build can be a
  // dry run: Jenkins learns a pipeline's own parameters only from a run.
  parameters {
    booleanParam('DRY_RUN', false, 'List what would be uploaded, without uploading anything')
  }
  // Its trigger too, as its Jenkinsfile declares it. Each seed run writes the
  // job anew, without what its runs added, so a trigger only the Jenkinsfile
  // declares would be gone after the seed, with no run left to bring it back.
  properties {
    pipelineTriggers {
      triggers {
        cron {
          spec('H * * * *')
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
      scriptPath('pipelines/bitwarden/clients/Jenkinsfile')
      lightweight(true)
    }
  }
}
