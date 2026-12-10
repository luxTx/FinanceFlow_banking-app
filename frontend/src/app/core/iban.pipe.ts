import { Pipe, PipeTransform } from '@angular/core';

/** Formatiert eine IBAN in 4er-Gruppen: DE89 3704 0044 ... */
@Pipe({ name: 'iban', standalone: true })
export class IbanPipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    return value ? value.replace(/(.{4})(?=.)/g, '$1 ') : '';
  }
}
