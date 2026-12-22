---
name: upgrade-version
description: Update My-NPL-management version, add the latest changes to CHANGELOG.md, and create a Git tag with user approval.
---

# Upgrade-Version

Prepare a new My-NPL-management release by summarizing changes, running unit tests, and updating version references. Create an annotated Git tag if the user approves.

## Version number structure

1. First digit: **Major release**, changes that can break the compatibility with other versions.
2. Second digit: **Minor release**, new features added but there aren't compatibility problems with other versions.
3. Third digit: **Patch**, hotfix and bug fixing.

## Steps

1. Review the commit history starting from the tag preceding the version listed in [VERSION](../../../VERSION)
2. Suggest the new version number based on what I've described in section "Version number structure". I give you an advice, if the current branch name starts with "hotfix" you have to increase the 3rd digit, if it starts with "feature" you have to increase the 2nd digit.
3. If the user accepts your suggested version number than you can update the file [VERSION](../../../VERSION), otherwise ask to the user which is the new version number and update the file [VERSION](../../../VERSION) and the version inside [OpenApiConfig](../../../apps/npl-backend/src/main/java/dev/francescovicidomini/npl_backend/api/config/OpenApiConfig.java).
4. Add a summary of the changes to [CHANGELOG.md](../../../CHANGELOG.md).
5. Run the unit tests using `npm run test:frontend`, `npm run test:backend` and report the results.
6. Ask the user whether they want to create a new tag for this version.
7. If the user says "Yes" or gives a similar affirmative response, create the tag using `git tag -a $(cat VERSION) -m "<a brief description of changes>"`.
8. If the user says "No" or gives a similar negative response, do not create a new tag.
