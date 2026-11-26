<?php
require_once 'config.php'; require_once 'conection.php'; $m=$_SERVER['REQUEST_METHOD']; $d=body();
if($m==='GET'){ $u=(int)($_GET['userId']??0); $q=$pdo->prepare('SELECT * FROM categories WHERE userId=? ORDER BY id'); $q->execute([$u]); respond($q->fetchAll()); }
if($m==='POST'){ $q=$pdo->prepare('INSERT INTO categories(userId,name,type) VALUES(?,?,?)'); $q->execute([(int)($d['userId']??0),$d['name']??'', $d['type']??'expense']); respond(['success'=>true,'id'=>(int)$pdo->lastInsertId()]); }
if($m==='PUT'){ $q=$pdo->prepare('UPDATE categories SET name=?,type=? WHERE id=? AND userId=?'); $q->execute([$d['name']??'', $d['type']??'expense',(int)($d['id']??0),(int)($d['userId']??0)]); respond(['success'=>true]); }
if($m==='DELETE'){ $q=$pdo->prepare('DELETE FROM categories WHERE id=? AND userId=?'); $q->execute([(int)($_GET['id']??$d['id']??0),(int)($_GET['userId']??$d['userId']??0)]); respond(['success'=>true]); }
respond(['success'=>false,'message'=>'Método não permitido.'],405);
