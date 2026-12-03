# Agent notes for `regulad/jobs`

<!-- LTeX: dictionary+=Jenkinsfiles -->
This repository holds the jobs of Jenkins at https://ci.regulad.xyz/, as Job DSL
and Jenkinsfiles. [README.md](README.md) says what each job does, how a change
reaches Jenkins, and how to write a pipeline that runs in its sandbox.

## One job per repository

- A job that builds or publishes another project sits at `<owner>/<repo>`,
  named as the project is on GitHub, as `mcMMO-Dev/mcMMO` and `z4yx/pam_rssh`
  do. That job is the one object in Jenkins that watches the repository,
  through its SCM polling or its `cron` trigger.
- A pipeline job runs one `Jenkinsfile`, with one set of triggers. Jenkins has
  no notion of several named pipelines inside one job.
- Never make `<owner>/<repo>` a folder to hold more than one job. A folder polls
  nothing, so the repository would no longer map to the one object that
  watches it. A folder and a job can't share a name in one parent either:
  turning an existing job into a folder makes Job DSL delete the job and
  create the folder, and the job's build history and artifacts go with it.
- A multibranch project is no way around this. It is one object per
  repository, but its children are that repository's branches and pull
  requests, each running the same `Jenkinsfile`.

## Agent images

- An image that Jenkins's agents run, where no published image has what their
  builds need, lives in `images/<label>/`, named for the agent label that runs
  it, as `images/podman-python/` is.
- Each has a workflow of its own, `.github/workflows/<label>.yml`, which
  `docker/github-builder`'s `build.yml` runs. It triggers only on a push to
  `main` that changes `images/<label>/**`, and tags the image with the commit.
- regulad/homelab pins that tag in Jenkins's configuration, so a new image
  reaches the agents only through a change there.

## Pipelines never merge refs

- No pipeline merges refs or rebases them, however deterministic its steps. A
  merge or a rebase can stop at a conflict, and completing it then takes an
  intelligence: a person, or an agent working for one.
- Refs are combined outside Jenkins, and the result is pushed as a ref of its
  own for a pipeline to build exactly as it is. The forks' `combo/<PR>-<PR>`
  branches, which `regulad/opentofu-registry` builds, are made this way: an
  upstream commit with each pull request's branch merged in.
