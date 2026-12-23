// FiniteSingularity: the folder of jobs for FiniteSingularity's projects, and
// its jobs.
folder('FiniteSingularity') {
  description("Packages of FiniteSingularity's projects, which Nexus at repo.regulad.xyz serves.")
}

// Composite Blur's releases into Nexus's obs-composite-blur-apt, as
// svc-obs-composite-blur-ci, a credential in Jenkins's own store. Each run reads
// its pipeline from this repository's main branch.
pipelineJob('FiniteSingularity/obs-composite-blur') {
  description("Composite Blur's Linux package, from https://github.com/FiniteSingularity/obs-composite-blur, into Nexus's obs-composite-blur-apt.")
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
      scriptPath('pipelines/FiniteSingularity/obs-composite-blur/Jenkinsfile')
      lightweight(true)
    }
  }
}
