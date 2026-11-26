<?php
require_once 'config.php'; require_once 'conection.php';
if($_SERVER['REQUEST_METHOD']==='GET') { $uid=(int)($_GET['userId']??0); if(!$uid) respond(['success'=>false,'message'=>'userId obrigatório.'],400); $q=$pdo->prepare('SELECT * FROM transactions WHERE userId=? ORDER BY date DESC, id DESC'); $q->execute([$uid]); respond($q->fetchAll()); }
$d=body(); $method=$_SERVER['REQUEST_METHOD'];
if($method==='POST') { $q=$pdo->prepare('INSERT INTO transactions(userId,description,amount,date,type,accountId,categoryId) VALUES(?,?,?,?,?,?,?)'); $q->execute([(int)($d['userId']??0),$d['description']??'',(float)($d['amount']??0),$d['date']??date('Y-m-d'),$d['type']??'expense',$d['accountId']??null,$d['categoryId']??null]); respond(['success'=>true,'id'=>(int)$pdo->lastInsertId()]); }
if($method==='PUT') { $q=$pdo->prepare('UPDATE transactions SET description=?,amount=?,date=?,type=?,accountId=?,categoryId=? WHERE id=? AND userId=?'); $q->execute([$d['description']??'',(float)($d['amount']??0),$d['date']??date('Y-m-d'),$d['type']??'expense',$d['accountId']??null,$d['categoryId']??null,(int)($d['id']??0),(int)($d['userId']??0)]); respond(['success'=>true,'updated'=>$q->rowCount()]); }
if($method==='DELETE') { $id=(int)($_GET['id']??$d['id']??0); $uid=(int)($_GET['userId']??$d['userId']??0); $q=$pdo->prepare('DELETE FROM transactions WHERE id=? AND userId=?'); $q->execute([$id,$uid]); respond(['success'=>true,'deleted'=>$q->rowCount()]); }
respond(['success'=>false,'message'=>'Método não permitido.'],405);
