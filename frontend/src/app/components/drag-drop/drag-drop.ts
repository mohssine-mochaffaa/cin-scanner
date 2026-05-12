import { HttpClient } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { Cin, DragDropService } from '../../services/drag-drop/drag-drop-service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-drag-drop',
  imports: [FormsModule],
  templateUrl: './drag-drop.html',
  styleUrl: './drag-drop.css',
})

export class DragDrop {

  private http = inject(HttpClient);

  dragDropService = inject(DragDropService);

  rectoFile!: File;
  versoFile!: File;

  rectoPreview: string | ArrayBuffer | null = null;
  versoPreview: string | ArrayBuffer | null = null;

  isDragging = false;
  isCorrecting = false;

 
  onRectoSelected(event: any) {

    const file = event.target.files[0];

    if (!file) return;

    this.rectoFile = file;

    const reader = new FileReader();

    reader.onload = () => {

      this.rectoPreview = reader.result;
    };

    reader.readAsDataURL(file);
  }

  
  onVersoSelected(event: any) {

    const file = event.target.files[0];

    if (!file) return;

    this.versoFile = file;

    const reader = new FileReader();

    reader.onload = () => {

      this.versoPreview = reader.result;
    };

    reader.readAsDataURL(file);
  }


  saveData(){
    this.dragDropService.saveData();
    this.isCorrecting = true;

  }

  correctData(){
    this.isCorrecting = true;
  }



  upload() {

    if (!this.rectoFile || !this.versoFile) {

      alert('Please upload recto and verso images');

      return;
    }

    const formData = new FormData();

    formData.append('recto', this.rectoFile);

    formData.append('verso', this.versoFile);

    this.http.post<Cin>(
      'http://localhost:8080/api/upload-file',
      formData
    )
    .subscribe({

      next: (res) => {

        this.dragDropService.showData(res);

        console.log(res);
      },

      error: (err) => {

        console.error(err);
      }
    });
  }
}