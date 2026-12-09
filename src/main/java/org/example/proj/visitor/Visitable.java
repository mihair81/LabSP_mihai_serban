package org.example.proj.visitor;

// Orice nod din arbore poate fi vizitat
public interface Visitable {

    void accept(BuildVisitor visitor);
}
