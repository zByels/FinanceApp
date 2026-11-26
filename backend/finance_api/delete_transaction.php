<?php
require_once 'config.php'; require_once 'conection.php'; $d=body(); $id=(int)($_GET['id']??$d['id']??0); $uid=(int)($_GET['userId']??$d['userId']??0);
$q=$pdo->prepare('DELETE FROM transactions WHERE id=? AND userId=?'); $q->execute([$id,$uid]); respond(['success'=>true,'deleted'=>$q->rowCount()]);
