# Security policy

## Reporting a vulnerability

Please **do not** report security vulnerabilities in public issues or pull
requests.

Email **services@ardc.edu.au** with "RLA Portal security" in the subject line,
and include:

- a description of the issue and its impact
- steps to reproduce, or a proof of concept
- the affected version or commit

We'll acknowledge your report and keep you informed while we investigate and
fix it.

## Deployment notes

The defaults in `.env.example` and `application.properties.sample` are for
local development only. For any shared or production deployment:

- use a strong `JWT_SECRET` (`openssl rand -base64 32`), shared only with the
  RLA registry
- don't expose Elasticsearch or Redis publicly, and enable authentication and
  TLS on them
- supply secrets through environment variables or a secrets manager, not in
  files packaged into the jar or image
- the bundled jQuery 1.7.2 is old and has known vulnerabilities; upgrading it
  is a welcome contribution
