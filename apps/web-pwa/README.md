# Nova Motors SaaS - Frontend (PWA)

## Architecture: Vertical Slices
We do NOT organize by file type (components, hooks). We organize by **FEATURE**.

```
src/features/
 ├── lead/
 │    ├── api/          # useLeadService.ts (Axios)
 │    ├── components/   # <LeadCard />
 │    ├── types/        # ILead.ts (Zod Schemas)
 │    └── hooks/        # useLeadScoring.ts
```

## Governance Laws (The 3 Laws)

### 1. Zod is the Guardian
Never trust the Backend blindly. Verify every JSON response.
`const lead = leadSchema.parse(response.data);`

### 2. Dumb Components vs Smart Hooks
Components (`.tsx`) only render HTML/UI.
Hooks (`.ts`) contain all logic, fetch, and state.

### 3. Feature Isolation
`features/inventory` must NEVER import `features/lead` directly.
Use URL parameters or Global State (Zustand) to communicate.
