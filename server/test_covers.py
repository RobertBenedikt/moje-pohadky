import unittest
from covers import lookup

class Test(unittest.TestCase):
    def test_match(self):
        rows=[dict(media_type='movie', title='Krtek',id=4,backdrop_path='/a.jpg',release_date='2001-02-01')]
        get=lambda *a,**kw: dict(results=rows)
        self.assertEqual(lookup('Krtek',get),'/a.jpg')
        self.assertIsNone(lookup('Krtek (2005)',get))
        self.assertIsNone(lookup('Krt',get))
        rows.append(dict(rows[0],release_date='2004-01-01'))
        self.assertIsNone(lookup('Krtek',get))
        self.assertEqual(lookup('Krtek 2001',get),'/a.jpg')
        rows.pop()
        rows[0]['adult']=True
        self.assertIsNone(lookup('Krtek',get))
        rows[0].update(adult=False,backdrop_path='https://invalid/a.jpg')
        self.assertIsNone(lookup('Krtek',get))
    def test_episode(self):
        def get(path,**params):
            if path=='search/tv':
                self.assertEqual(params['include_adult'],'false')
                return dict(results=[dict(name='Pohádky',id=3)])
            self.assertEqual(path,'tv/3/season/1/episode/4')
            return dict(still_path='/still.jpg')
        self.assertEqual(lookup('Pohadky.S01E04.uvod',get),'/still.jpg')
    def test_camera(self):
        self.assertIsNone(lookup('VID_001',None))
    def test_choices(self):
        from covers import choices
        def get(path,**params):
            self.assertEqual(params['query'],'Krtek')
            self.assertEqual(params['include_adult'],'false')
            rows=[dict(media_type='movie',title='Krtek',release_date='2000-01-02',poster_path='/p.jpg',backdrop_path='/b.jpg')]
            rows.extend([dict(rows[0],adult=True,poster_path='/bad.jpg'),
                         dict(rows[0],release_date='2005',poster_path='/wrong.jpg'),
                         dict(rows[0],poster_path='https://invalid/img.jpg')])
            return dict(results=rows)
        self.assertEqual([x['path'] for x in choices('Krtek (2000)',get)],['/b.jpg','/p.jpg'])
