# Contributing

Issues and pull requests are welcome.

This package is developed in Rhimic's private monorepo, and this repository is a copy exported
from it at each release. So a pull request here is reviewed as usual, but not merged directly:
once it's accepted, we apply it in the monorepo, close the pull request with a comment, and the
change arrives here with the next release. "Closed" doesn't mean rejected.

To check a change:

```sh
npm install
npm run fmt
npm run lint
npm run typecheck
```

By contributing, you agree to license your work under the [MIT licence](LICENSE).
