# The image of Jenkins's podman-python agents, which regulad/homelab starts for
# builds labeled podman-python: jenkins/inbound-agent's Red Hat UBI 9 variant,
# with its JDK 21, git and curl, and its base's Python 3 as python3, plus these
# from UBI 9's repositories:
#
# - python-unversioned-command, so that `python` runs it too, as LTeX+ LS's
#   Maven build expects. The base has python3 alone.
# - binutils, for objcopy: on Linux, jlink's --strip-debug runs it on each
#   native binary, and fails where it is missing. LTeX+ LS's
#   tools/createBinaryArchives.py links its runtimes with --strip-debug.
#
# The same release as homelab's podman agents run (the podman template in its
# Jenkins host's jenkins_agent_templates).
FROM docker.io/jenkins/inbound-agent:3395.v6e5377b_0fb_3c-5-rhel-ubi9-jdk21

# As the base's own Dockerfile installs its packages (jenkinsci/docker-agent's
# rhel/ubi9/Dockerfile): as root, from UBI's repositories, then back to jenkins.
USER root
RUN dnf install --disableplugin=subscription-manager --setopt=install_weak_deps=0 --setopt=tsflags=nodocs -y \
      binutils \
      python-unversioned-command \
    && dnf clean --disableplugin=subscription-manager all \
    && python --version \
    && objcopy --version
USER jenkins
