#!/bin/bash

for i in {1..100};
do
  echo app 1: $i . . .
  ${HOME}/bin/pgnutil -i ~/Documents/engine_games.pgn -perf -s Event > /dev/null 2>> app1.out
done

for i in {1..100};
do
  echo app 2: $i . . .
  ${HOME}/Documents/code/pgnutil/dist/pgnutil -i ~/Documents/engine_games.pgn -perf -s Event > /dev/null 2>> app2.out
done
