package org.example;


import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Updates.set;

public class StudentDAO {
    private final MongoCollection<Document> collection;

    public StudentDAO() {
        this.collection = MongoDBConnection.getDatabase().getCollection("students");
    }

    public boolean addStudent(Student s) {
        // prevent duplicate studentId
        if (collection.find(Filters.eq("studentId", s.getStudentId())).first() != null) {
            return false;
        }
        Document doc = new Document("studentId", s.getStudentId())
                .append("name", s.getName())
                .append("age", s.getAge())
                .append("email", s.getEmail())
                .append("course", s.getCourse());
        collection.insertOne(doc);
        return true;
    }

    public boolean updateStudent(Student s) {
        Document existing = collection.find(Filters.eq("studentId", s.getStudentId())).first();
        if (existing == null) return false;
        collection.updateOne(Filters.eq("studentId", s.getStudentId()),
                new Document("$set", new Document("name", s.getName())
                        .append("age", s.getAge())
                        .append("email", s.getEmail())
                        .append("course", s.getCourse())));
        return true;
    }

    public boolean deleteStudent(int studentId) {
        var result = collection.deleteOne(Filters.eq("studentId", studentId));
        return result.getDeletedCount() > 0;
    }

    public Student findById(int studentId) {
        Document doc = collection.find(Filters.eq("studentId", studentId)).first();
        return doc == null ? null : documentToStudent(doc);
    }

    public List<Student> findByName(String name) {
        List<Student> list = new ArrayList<>();
        MongoCursor<Document> cursor = collection.find(Filters.regex("name", "(?i)" + name)).iterator();
        try {
            while (cursor.hasNext()) {
                list.add(documentToStudent(cursor.next()));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    public List<Student> listAll() {
        List<Student> list = new ArrayList<>();
        MongoCursor<Document> cursor = collection.find().iterator();
        try {
            while (cursor.hasNext()) {
                list.add(documentToStudent(cursor.next()));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    private Student documentToStudent(Document doc) {
        Student s = new Student();
        s.setStudentId(doc.getInteger("studentId"));
        s.setName(doc.getString("name"));
        s.setAge(doc.getInteger("age", 0));
        s.setEmail(doc.getString("email"));
        s.setCourse(doc.getString("course"));
        return s;
    }
}
