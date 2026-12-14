# AOS CRM Application (Fortify to UCMDB integration demo)

Small Java 17 / Maven service used to demonstrate OpenText Fortify on Demand results flowing into OpenText UCMDB.

- **FoD application:** `vdeng-aos-crm-application-cmdb-integration` (release `main`)
- **UCMDB CI:** AOS CRM Application (`46c72ab003733a94b02e0babe1c7727b`, `business_application`)
- **Expected result:** a handful of Medium and Low findings only, so the CI is set to `Not Vulnerable`

`CrmAdminTools` deliberately contains low-impact security weaknesses fed only from the operator's command line (path manipulation, log forging, MD5 checksum, regex from input, `java.util.Random` correlation ID). It also pulls in older `commons-io` 2.6 and `commons-lang3` 3.12.0, which carry Medium-severity CVEs only, so open source scanning reports a few Medium findings. (On this FoD tenant the FoD(Legacy) static scan policy filters out most low-impact static findings.)

## Pipeline

`.github/workflows/fortify-ucmdb.yml` runs on every push to `main`:

1. Fortify on Demand SAST + SCA scan (fortify/github-action@v3)
2. `fcli fod release get` reads the release's Critical/High/Medium/Low counts and policy verdict
3. `.github/scripts/update-ucmdb.sh` authenticates to the UCMDB REST API and writes `vulnerability_details` and `vulnerability_status` onto the CI

Status is `Vulnerable` when there are any Critical or High issues, otherwise `Not Vulnerable`.

Required secrets (org or repo): `FOD_TENANT`, `FOD_USER`, `FOD_PAT`, `UCMDB_USER`, `UCMDB_PASSWORD`.

## Build

```
mvn package
java -jar target/aos-crm-application-1.0.0.jar
```
