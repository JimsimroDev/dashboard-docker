import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    title: 'Resumen · Docker Deck',
    loadComponent: () =>
      import('./features/overview/overview.component').then((m) => m.OverviewComponent),
  },
  {
    path: 'containers',
    title: 'Contenedores · Docker Deck',
    loadComponent: () =>
      import('./features/containers/containers-list.component').then((m) => m.ContainersListComponent),
  },
  {
    path: 'containers/:id',
    title: 'Contenedor · Docker Deck',
    loadComponent: () =>
      import('./features/containers/container-detail.component').then((m) => m.ContainerDetailComponent),
  },
  {
    path: 'images',
    title: 'Imágenes · Docker Deck',
    loadComponent: () =>
      import('./features/images/images-list.component').then((m) => m.ImagesListComponent),
  },
  {
    path: 'images/:id',
    title: 'Imagen · Docker Deck',
    loadComponent: () =>
      import('./features/images/image-detail.component').then((m) => m.ImageDetailComponent),
  },
  {
    path: 'networks',
    title: 'Redes · Docker Deck',
    loadComponent: () =>
      import('./features/networks/networks-list.component').then((m) => m.NetworksListComponent),
  },
  {
    path: 'volumes',
    title: 'Volúmenes · Docker Deck',
    loadComponent: () =>
      import('./features/volumes/volumes-list.component').then((m) => m.VolumesListComponent),
  },
  { path: '**', redirectTo: '' },
];
