import { NextRequest, NextResponse } from 'next/server';

export function middleware(request: NextRequest) {
  // 1. Generate Random Nonce (Base64)
  const nonce = Buffer.from(crypto.randomUUID()).toString('base64');
  
  // 2. Build CSP Policy
  // 'strict-dynamic' allows trusted scripts to load others (e.g. GTM loading GA)
  // 'unsafe-inline' is often required for Next.js internal scripts even with nonce in strict mode, 
  // checking Next.js docs recommendation. Usually 'nonce-...' suffices but we allow 'unsafe-inline' 
  // for styles if using Emotion/StyledComponents, but here we use Tailwind so strict is fine.
  // We keep it strict.
  
  const cspHeader = `
    default-src 'self';
    script-src 'self' 'nonce-${nonce}' 'strict-dynamic';
    style-src 'self' 'nonce-${nonce}' 'unsafe-inline';
    img-src 'self' blob: data:;
    font-src 'self';
    object-src 'none';
    base-uri 'self';
    form-action 'self';
    frame-ancestors 'none';
    block-all-mixed-content;
    upgrade-insecure-requests;
  `;

  // 3. Inject Headers
  const requestHeaders = new Headers(request.headers);
  requestHeaders.set('x-nonce', nonce); // For App to read/inject in <Script>
  requestHeaders.set('Content-Security-Policy', cspHeader.replace(/\s{2,}/g, ' ').trim());

  const response = NextResponse.next({
    request: { headers: requestHeaders },
  });
  
  response.headers.set('Content-Security-Policy', cspHeader.replace(/\s{2,}/g, ' ').trim());

  return response;
}

export const config = {
  matcher: [
    /*
     * Match all request paths except for the ones starting with:
     * - api (API routes)
     * - _next/static (static files)
     * - _next/image (image optimization files)
     * - favicon.ico (favicon file)
     */
    '/((?!api|_next/static|_next/image|favicon.ico).*)',
  ],
};
