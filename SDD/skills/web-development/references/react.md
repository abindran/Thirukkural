# React

The app runs only in the browser, built with Vite. NEVER use patterns for Next.js, server rendering, or server components. Before using an API, check that the React version in `webApp/package.json` has it.

## Keep it simple

- Before writing a component, hook, or helper, look for one in `webApp/src/` that already does it, and use or extend that. NEVER leave two that do the same.
- NEVER add an abstraction, prop, option, or wrapper for a need that does not exist yet. Extract shared code once a second place uses it.
- Put logic that other apps need too in `sharedLogic/`, not in React.
- NEVER add a dependency for something that React, the browser, or a few lines of code can do. Ask the user before adding one.
- Delete code that your change leaves unused.

## Components

- Give a component one purpose, and split it when it gains a second.
- NEVER add boolean props that switch a component between modes, such as `isEditing` and `isCompact`. Write a component for each variant, and share their parts.
- Pass content as `children`, not through `renderHeader`-style props. Use a function only when the parent must give data to the content.
- NEVER define a component inside another one. React then recreates it on every render, and its state and input focus are lost. Pass props instead.
- Use the HTML element made for the job, such as `button` or `ul`, before a `div` with a role.
- Give list items a `key` from their data, never their position in the list, unless the list never changes.

## State

- Keep state in the component that uses it. Move it up to the closest shared parent only when a second component needs it. Use context only when passing props through several levels gets in the way.
- Calculate what you can while rendering. NEVER copy props or other state into state.
- To reset a component when its data changes, give it a different `key`. NEVER reset it in an effect.
- When the new state depends on the old one, pass a function: `setCount((count) => count + 1)`.
- If the first value is expensive to calculate, pass a function to `useState`.
- Keep a value that the page does not show, such as a timer id, in a ref.

## Effects

- Use an effect only to connect to something outside React, such as a timer, a browser API, or a subscription, and clean it up.
- Put the response to a click or a submit in its event handler, never in state that an effect watches.
- Give each effect one job, and depend on single values such as `user.id` rather than whole objects.

## Loading data

- Show what the user needs to know while data loads, when there is none, and when loading fails. NEVER catch an error only to hide it.
- Start requests that do not depend on each other together, with `Promise.all`.
- Ignore or cancel a request whose answer is no longer needed, so that an old answer never replaces a newer one.

## Performance

Measure first. NEVER add any of these without a slowness that you saw:

- `memo`, `useMemo`, and `useCallback`.
- `useDeferredValue`, for typing that lags while a long list is filtered. Calculate the filtered list with `useMemo` from the deferred value.
- `content-visibility: auto` in the styles, for long lists that are mostly off the screen.
- `lazy`, for a large part of the app that few visits need.
