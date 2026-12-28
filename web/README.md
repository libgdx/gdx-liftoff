# Liftoff-web - architecture, rationale

## Forces

### UX forces

1. Keeping up with the Joneses: Java frameworks with complex builds are expected to have web setup tools (see [Quarkus](https://code.quarkus.io/), [Micronaut](https://micronaut.io/launch/), [Spring Initializr](https://start.spring.io/)).

2. Downloading and running a jar is a lot of friction, especially now that on most setups a double-click is not enough.

3. It feels more natural to download a project and place it wherever I want, than to run an executable jar and select the folder from a file dialog (admittedly, this is subjective).

4. HTML GUI integrates better into common flows: it's easier to share, easier to bookmark, has full keyboard navigation, works on a phone.

### Social forces

1. Liftoff is **the** programmatic embodiment of LibGDX Bill-Of-Materials and the common ground for LibGDX devs, bloggers, videos etc. Starting a new setup tool could theoretically benefit some greenfield projects, but it would forsake invaluable institutional knowledge and community wisdom.

2. Liftoff's maintenance is pivotal to LibGDX community, and the steady stream of new versions is what makes LibGDX seem alive - at least to newcomers. Adding a web interface cannot make it any more difficult to perform this duty.

### Technical forces

1. HTML/JS is the state-of-the-art for building business-style GUI. It has decades of investment from the industry's greatest companies, and a number of business deployments that dwarfs any other GUI technology.

2. Liftoff is written in a mix of Kotlin and Java.


## The Architecture

Liftoff-web is a separate Gradle module; any changes to the web code are strictly contained and errors cannot ripple up to the core Liftoff app.

The web code has three components:

- `liftoff-core.js` is just the logic from Liftoff (no UI code, no GDX), compiled with TeaVM into a standalone Javascript library. There is a bit of Kotlin code there, but its main role is just to define the interface for exposing Liftoff API to Javascript code.
- `liftoff.js` wraps `liftoff-core.js` and provides higher-level utilities: catalog loading, validation, fetching static generator resources, and packing the generated project into a ZIP file.
- `app.js` and `index.html` together form the front-end. They delegate all logic to `liftoff.js`, and are only concerned with displaying the GUI and performing some GUI logic (displaying validation errors, collapsing panes etc).

The front-end is twice-removed from the logic, which makes it pliant and easy to vibe around.

### Decisions

1. A lot of text used in the GUI (platform descriptions, extension details etc) lives in property files; as it stands, there is no obvious, elegant way to share those files with the front-end. One tempting approach would be to generate JS data objects from those property files on build-time. For now, I decided to copy them verbatim to the web application. This adds the complexity of parsing property files (mostly just lines of code) to our JS app, but feels less magical or intrusive.

