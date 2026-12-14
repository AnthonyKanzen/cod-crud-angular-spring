
import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'categories'
})
export class CategoriesPipe implements PipeTransform {

  transform(category: string): string {
    switch (category?.toLowerCase()) {
      case 'front-end':
      case 'frontend':
        return 'terminal';

      case 'back-end':
      case 'backend':
        return 'local_cafe';

      case 'banco-de-dados':
        return 'inventory_2';

      default:
        return 'school';
    }
  }
}
