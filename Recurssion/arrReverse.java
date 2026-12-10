import java.util.Scanner;
public class arrReverse {
    public static void  printArray(int a[],int left ,int  right){
        if(left >= right){
            return;
        }
        int temp =a[left];
        a[left]= a[right];
        a[right]= temp;
        printArray(a, left+1, right-1);
    }

    public static void main(String[] args) {
        Scanner sc  = new Scanner(System.in);
        System.out.print("Enter the value of n: ");
        int  n =sc.nextInt();

        int[] a = new int[n];
        System.out.println("Enter the Array Elements: ");
        for(int i=0;i<n;i++){
            a[i]= sc.nextInt();
        }

        printArray(a, 0, n-1);

        System.out.println("Reversed Array is: ");
        for(int i=0;i<n;i++){
            System.out.print(a[i] + " ");
        }

        sc.close();
    }
}
