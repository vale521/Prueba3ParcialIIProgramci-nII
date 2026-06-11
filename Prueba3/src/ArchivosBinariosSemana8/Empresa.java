/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ArchivosBinariosSemana8;

import java.io.IOException;
import java.util.Scanner;

/**
 *
 * @author valer
 */
public class Empresa {
    public static void main(String[] args) {
        Scanner lea= new Scanner(System.in);
        int opcion=0;
        
        do
        {
            try
            {
                System.out.println("\n\nMENU\n1) Agregar Empleado\n2) Listar Empleado no Despedido\n3) Agregar Venta a Empleado\n4) Pagar Empleado\n5) Despedir Empleado\n6) Salir\nEscoja una opción: ");
                opcion= lea.nextInt();
                switch(opcion)
                {
                    case 1:
                        
                }
            }
            catch(Exception e)
            {
                System.out.println("ERRROR");
            }
        }while(opcion!=7);
        
    }
}
