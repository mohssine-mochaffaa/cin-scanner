import { Component } from '@angular/core';
import { DragDrop } from '../../components/drag-drop/drag-drop';

@Component({
  selector: 'app-home',
  imports: [DragDrop],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {}
