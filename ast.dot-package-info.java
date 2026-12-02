digraph {
n0 [label="root (CompilationUnit)"];
n1 [label="packageDeclaration (PackageDeclaration)"];
n0 -> n1;
n2 [label="name (Name)"];
n1 -> n2;
n3 [label="identifier='web'"];
n2 -> n3;
n4 [label="qualifier (Name)"];
n2 -> n4;
n5 [label="identifier='configuration2'"];
n4 -> n5;
n6 [label="qualifier (Name)"];
n4 -> n6;
n7 [label="identifier='commons'"];
n6 -> n7;
n8 [label="qualifier (Name)"];
n6 -> n8;
n9 [label="identifier='apache'"];
n8 -> n9;
n10 [label="qualifier (Name)"];
n8 -> n10;
n11 [label="identifier='org'"];
n10 -> n11;
}