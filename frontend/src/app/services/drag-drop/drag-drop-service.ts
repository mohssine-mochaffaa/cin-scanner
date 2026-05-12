import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';

export interface Cin{
  cin: string
  expiryDate: Date | null
  lastName: string
  name: string,
  address: string,
  sex:string,
  etatCivilNumber:string
}

@Injectable({
  providedIn: 'root',
})

export class DragDropService {
  private cneDataSignal = signal<Cin>({
    name:"",
    expiryDate: null,
    lastName: "",
    cin: "",
    address: "",
    sex:"",
    etatCivilNumber:""
  });


  private http = inject(HttpClient);
  cin = this.cneDataSignal.asReadonly();


  showData(res:Cin){
    this.cneDataSignal.set(res);
  }

  saveData(){

  const data = {
    name: this.cin().name,
    lastName: this.cin().lastName,
    cin: this.cin().cin,
    expiryDate: this.cin().expiryDate,
    address: this.cin().address,
    sex:this.cin().sex,
    etatCivilNumber:this.cin().etatCivilNumber
  };

    this.http.post<Cin>('http://localhost:8080/api/upload-file/saveData', data,{
      headers: {
        'Content-Type': 'application/json'
      }}).subscribe({
      next: (res) => {
        alert("les informations sont sauvgarder parfaitement");
        console.log(res);
      },

      error: (err) => {

        console.error(err);
      }
    })
  }

}
