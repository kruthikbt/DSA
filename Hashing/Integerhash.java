
package Chap3_Hashing;
import java.util.Scanner;

public class Integerhash {
    Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter the value of n: ");
        int n =sc.nextInt();

    
        int[] a = new int[n];
        System.out.println("Enter the Array Elements: ");
        for(int i=0;i<n;i++){
            a[i]=sc.nextInt();
        }

        //prestoring the value for frequency.
        int hash[] = new int[50];
        for(int i=0;i<n;i++){
            hash[a[i]] ++;
        }
        System.out.print("Enter the number of Queries /Questions: ");
        int q = sc.nextInt();

        while(q>0){
            System.out.print("Enter the number whose frequency needed to be calculated: ");
            int number = sc.nextInt();
            System.out.println(hash[number]);
            q--;  //reducing the number of questions asked by 1 each time.
        }
        sc.close();
    }
}
