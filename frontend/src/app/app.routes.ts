import { Routes } from '@angular/router';
import { ProjetsPage } from './projets.page';
import { RecettePage } from './recette.page';

export const routes: Routes = [
  { path: '', component: ProjetsPage },
  { path: 'recette/:token', component: RecettePage },
  { path: '**', redirectTo: '' },
];
