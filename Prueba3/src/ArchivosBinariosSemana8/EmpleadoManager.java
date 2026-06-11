/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ArchivosBinariosSemana8;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

/**
 *
 * @author valer
 */
public class EmpleadoManager {
    private RandomAccessFile rcods, remps;//registro empleado y codigo
    /*
    Formato codigo, emp;
    1- Codigo.emp//contador para saber el ultimo codigo almacenado
       int code;
    2- Empleados
       int code;
       String name;
       double salario;
       long cdate;FechaContratación minisegundos
       long tdate;
       
    */
    
    public EmpleadoManager()
    {
        try
        {
            File mf= new File("company");//referenciaUtilitaria
            mf.mkdir();//solo una al inicio
            rcods= new RandomAccessFile("company/codigo.emp", "rw");
            remps= new RandomAccessFile("company/emplado.emp", "rw");
            
        }
        catch(IOException e)
        {
            System.out.println(e.getMessage());
        }
    }
    
    private void initCodes() throws IOException
    {
        if(rcods.length()==0)//length devuelve tamaño en bytes
        {
            rcods.writeInt(0);
        }
    }
    
    private int getCode() throws IOException
    {
        rcods.seek(0);
        int code =rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code+1);
        return code;
    }
    
    public void addEmployee(String name, double salary) throws IOException
    {
        remps.seek(remps.length());
        int code= getCode();
        remps.writeInt(code);
        remps.writeUTF(name);
        remps.writeDouble(salary);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0);
        //crear folder
    }
    private String employeeFolder(int code)//crea la ruta de la carpeta de cada empleado independiente
    {
        return "company/employee"+code;
    }
    
    private RandomAccessFile salesFilefor(int code) throws IOException
    {
        String dirPadre= employeeFolder(code);
        int yearActual= Calendar.getInstance().get(Calendar.YEAR);
        //si esta carpeta no está creada, lanzará FileNotFoundException que significa que no pudo encontrar dicha carpeta y no crea el archivo de ventas.
        String path= dirPadre+"/ventas"+yearActual+".emp";
        return new RandomAccessFile(path, "rw");
    }
    
    /*
    formato ventaAñoActual:
    double monto;
    boolean pago;//pago de mes a empleado
    */
    
    private void createSaleFileFor(int code) throws IOException
    {
        RandomAccessFile ryear= salesFilefor(code);
        if(ryear.length()==0)
        {
            for (int mes = 0; mes < 12; mes++) 
            {
                ryear.writeDouble(0);//monto
                ryear.writeBoolean(false);//si ya le pagaron ese mes
            }
        }
    }
    
    private void createEmployeeFolder(int code) throws IOException
    {
        File edir= new File(employeeFolder(code));
        edir.mkdir();
        createSaleFileFor(code);
    }
    
    public void employeeList() throws IOException//lista de los empleados no despedidos
    {
        remps.seek(0);
        while(remps.getFilePointer()<remps.length())
        {
            int code= remps.readInt();
            String name= remps.readUTF();
            double sal=remps.readDouble();
            Date fecha= new Date(remps.readLong());
            if(remps.readLong()==0)
            {
                System.out.println(code+"-"+name+"-"+" - Lps. "+sal+"Contratado el: "+fecha);
            }
        }
    }
    
    private boolean isEmployeeActive(int code) throws IOException
    {
        remps.seek(0);
        while(remps.getFilePointer()<remps.length())
        {
            int code2= remps.readInt();
            long pos= remps.getFilePointer();
            remps.readUTF();
            remps.skipBytes(16);
            if(remps.readLong()==0 /*si no está despedido*/&& code2==code/*codigo coicide*/)
            {
                remps.seek(pos);
                return true;
            }
        }
        return false;
    }
    
    public boolean fireEmployee(int code) throws IOException//despedido
    {
        if(isEmployeeActive(code)==true)
        {
            String name= remps.readUTF();
            remps.skipBytes(16);
            remps.writeLong(new Date().getTime());
            System.out.println("Despidiendo a "+name);
            return true;
        }
        return false;
    }
    
    
     public void addSaleToEmployee(int code, double monto) throws IOException
    {
        int year=Calendar.getInstance().get(Calendar.YEAR); 
        int mes=Calendar.getInstance().get(Calendar.MONTH); 
                
        RandomAccessFile file= new RandomAccessFile(employeeFolder(code)+"/ventas"+year+".emp", "rw");
        long pos= (mes)*9;
        file.seek(pos);
        double montoActual= file.readDouble();
        file.seek(pos);
        file.writeDouble(montoActual+monto);
        file.close();
    }
     
    public RandomAccessFile billsFileFor(int code) throws IOException
    {
         RandomAccessFile file= new RandomAccessFile(employeeFolder(code)+"/recibos.emp", "rw");
         return file;
    }
    public void payEmployee(int code) throws IOException
    {
        int year=Calendar.getInstance().get(Calendar.YEAR); 
        int mes=Calendar.getInstance().get(Calendar.MONTH); 
                
        
        File file= new File(employeeFolder(code));
        if(file.exists()==true)
        {
            RandomAccessFile archivo= salesFilefor(code);
            
            long pos= (mes)*9;
            archivo.seek(pos+8);
            if(archivo.readBoolean()==false)
            {
                double ventasMes= archivo.readDouble();
                remps.seek(0);
                String nombre="";
                double salarioBase=0;
                while(remps.getFilePointer()<remps.length())
                {
                    int codigo=remps.readInt();
                    String name= remps.readUTF();
                    double salario= remps.readDouble();
                    remps.readLong();
                    long fechaSalida=remps.readLong();
                    if(codigo==code && fechaSalida==0)
                    {
                        nombre=name;
                        salarioBase=salario;
                        break;
                    }
                }
                
                double sueldo=salarioBase+(ventasMes*0.10);
                double deduccion= sueldo*0.035;
                double total= sueldo-deduccion;
                RandomAccessFile recibos= billsFileFor(code);
                recibos.seek(recibos.length());
                recibos.writeLong(new Date().getTime());
                recibos.writeDouble(sueldo);
                recibos.writeDouble(sueldo);
                recibos.writeInt(year);
                recibos.writeInt(mes+1);
                recibos.close();
                
                archivo.seek(pos+8);
                archivo.writeBoolean(true);
                archivo.close();
                System.out.println("Empleado "+nombre+" se le pagó Lps. "+total);
                
                
            }
            else
            {
                archivo.close();
                System.out.println("No se pudo pagar.");
            }
        }
        else
        {
            System.out.println("No se pudo pagar.");
        }
    }
    public double getVentaMes(int code, int year, int mes) throws IOException
    {
        RandomAccessFile file= new RandomAccessFile(employeeFolder(code)+"/ventas"+year+".emp", "r");
        long pos= (mes-1)*9;
        file.seek(pos);
        double monto= file.readDouble();
        file.close();
        return monto;
    }
    public boolean isEmployeePayed(int code) throws IOException
    {
        int year=Calendar.getInstance().get(Calendar.YEAR); 
        int mes=Calendar.getInstance().get(Calendar.MONTH); 
         
        RandomAccessFile file= salesFilefor(code);
        long pos= (mes)*9;
        file.seek(pos+8);
        boolean pagado= file.readBoolean();
        file.close();
        return pagado;
    }
    
    public void printEmployee(int code) throws IOException
    {
        remps.seek(0);
        String nombre="";
        double salary= 0;
        long fecha=0;
        boolean seEncontró=false;
        while(remps.getFilePointer()<remps.length())
        {
            int codigo=remps.readInt();
            nombre= remps.readUTF();
            salary= remps.readDouble();
            fecha= remps.readLong();
            long salida= remps.readLong();
            if(codigo==code)
            {
                seEncontró=true;
                System.out.println("Codigo: "+codigo+"\nNombre: "+nombre+"\nSalario: "+salary+"\nFecha de Contratación: "+fecha);
                break;
            }
        }
        
        if(seEncontró==false)
        {
            System.out.println("Empleado no encontrado.");
            return;
        }
        
        int year=Calendar.getInstance().get(Calendar.YEAR); 
        RandomAccessFile ventas= salesFilefor(code);
        double totalVentas=0;
        
        System.out.println("VENTAS DEL AÑO "+year);
        for (int mes = 0; mes < 12; mes++) 
        {
            long pos=mes*9;
            ventas.seek(pos);
            double monto= ventas.readDouble();
            ventas.readBoolean();
            totalVentas+=monto;
            System.out.println("MES "+mes+" : "+monto);
        }
        ventas.close();
        
        System.out.println("\nTotal Ventas del año: "+totalVentas);
        RandomAccessFile recibos= billsFileFor(code);
        int pago=0;
        
        while(remps.getFilePointer()<remps.length())
        {
            recibos.readLong();
            recibos.readDouble();
            recibos.readDouble();
            recibos.readInt();
            recibos.readInt();
            pago++;
        }
        System.out.println("Total de pagos realizados: "+pago);
    }
    
    
}
