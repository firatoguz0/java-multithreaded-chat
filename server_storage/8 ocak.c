#include <stdio.h>
//p tanýmlanýrken *p olarak gösterilir

//int main(){
//int *p=(int*)malloc(sizeof(int));
void degistir(int a){
	a=a*2;
	
}
int main(){
	int a=2;
	degistir(a);
	printf("%d",a);
}
void degistirpointer(int *p){//referans ile caðýrma
	*p=(*p)*2;
}
int main(){
	int a=3;
	degistirpointer(&a);
	printf("%d",a);
}*/
/*int top,carp;//global deðiþken
int toplamvecarpim(int x,int y){
	int toplam=x+y;
	int carpim=x*y;
	return toplam;
	 top=x+y;
	 carp=x*y;
	 return carp;
					
}
int main(){
	toplamvecarpim(2,5);
	printf("%d %d",top,carp);
}
