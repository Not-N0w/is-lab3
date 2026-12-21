import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../environment';

export interface ImportItemDto {
  id: number;
  status: 'PENDING' | 'SUCCESS' | 'FAILED';
  objectsCount: number | null;
  username: string;
  hasFile: boolean;
}

@Injectable({ providedIn: 'root' })
export class ImportService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/import`;

  importFile(file: File) {
    const data = new FormData();
    data.append('file', file);
    return this.http.post(this.url, data, { responseType: 'text' });
  }

  getHistory() {
    return this.http.get<ImportItemDto[]>(`${this.url}/history`);
  }

  download(id: number) {
    return this.http.get(`${this.url}/${id}/file`, { responseType: 'blob' });
  }
}
