import { Component, inject, OnInit, signal } from '@angular/core';
import { Button } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { Tag } from 'primeng/tag';
import { ImportItemDto, ImportService } from '../../service/ImportService';

@Component({
  selector: 'app-import-history-table',
  imports: [Button, TableModule, Tag],
  templateUrl: './import-history-table.html',
  styleUrl: '../table.scss',
})
export class ImportHistoryTable implements OnInit {
  private importService = inject(ImportService);
  protected history = signal<ImportItemDto[]>([]);

  ngOnInit() {
    this.reload();
  }

  reload() {
    this.importService.getHistory().subscribe((items) => this.history.set(items));
  }

  protected download(id: number) {
    this.importService.download(id).subscribe(blob => {
      const link = document.createElement('a');
      link.href = URL.createObjectURL(blob);
      link.download = `import-${id}.yaml`;
      link.click();
      setTimeout(() => URL.revokeObjectURL(link.href), 1000);
    });
  }

  protected statusTagSeverity(status: ImportItemDto['status']): 'success' | 'danger' | 'warn' {
    if (status === 'PENDING') return 'warn';
    return status === 'SUCCESS' ? 'success' : 'danger';
  }
}
