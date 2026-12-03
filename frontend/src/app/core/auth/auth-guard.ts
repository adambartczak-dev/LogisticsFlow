import { inject } from '@angular/core';

import {
  CanActivateFn,
  Router
} from '@angular/router';

import { AuthService } from './auth-service';

export const authGuard: CanActivateFn = () => {

  const auth = inject(AuthService);

  const router = inject(Router);

  if (!auth.authenticated()) {

    return router.createUrlTree(['/login']);

  }

  if (!auth.canRead()) {

    return router.createUrlTree(['/forbidden']);

  }

  return true;

};

export const operatorGuard: CanActivateFn = () => {

  const auth = inject(AuthService);

  const router = inject(Router);

  if (!auth.authenticated()) {

    return router.createUrlTree(['/login']);

  }

  if (!auth.canOperate()) {

    return router.createUrlTree(['/forbidden']);

  }

  return true;

};