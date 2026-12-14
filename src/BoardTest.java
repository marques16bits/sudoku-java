public class BoardTest {
 public static void main(String[] args){for(int blanks:new int[]{35,45,52}){Board b=new Board(blanks);int[][] a=new int[9][9];for(int r=0;r<9;r++)for(int c=0;c<9;c++){a[r][c]=b.answer(r,c);if(b.initial(r,c)!=0&&b.initial(r,c)!=a[r][c])throw new AssertionError("Pista inválida");}for(int r=0;r<9;r++)for(int c=0;c<9;c++)if(a[r][c]<1||a[r][c]>9||!Board.allowed(a,r,c,a[r][c]))throw new AssertionError("Solução inválida");}System.out.println("Testes de tabuleiro passaram.");}
}
