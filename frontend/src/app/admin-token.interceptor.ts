import { HttpInterceptorFn } from '@angular/common/http';

/** Ajoute le jeton d'administration (saisi par le prestataire) aux appels /api/projets. */
export const adminTokenInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.url.startsWith('/api/projets')) {
    let token: string | null = null;
    try {
      token = sessionStorage.getItem('feuvert-admin-token');
    } catch {
      token = null;
    }
    if (token) req = req.clone({ setHeaders: { 'X-Admin-Token': token } });
  }
  return next(req);
};
